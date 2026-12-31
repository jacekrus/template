package com.example.template.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.template.support.PostgresTestConfiguration;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class FlywayMigrationIT extends PostgresTestConfiguration {
  @Autowired DataSource source;

  @Test
  void upgradesFreshSchemaThroughEachVersion() {
    String schema = "migration_" + UUID.randomUUID().toString().replace("-", "");
    var config = Flyway.configure().dataSource(source).schemas(schema);
    var migrations = config.load().info().pending();
    assertThat(migrations).isNotEmpty();
    var jdbc = new org.springframework.jdbc.core.JdbcTemplate(source);
    for (var migration : migrations) {
      config.target(migration.getVersion()).load().migrate();
      if (migration.getVersion().toString().equals("1"))
        jdbc.update(
            "insert into " + schema + ".notes(id,title,body) values(?,?,?)",
            UUID.randomUUID(),
            "legacy",
            "body");
      if (migration.getVersion().toString().equals("2")) {
        jdbc.update(
            "insert into "
                + schema
                + ".users(email,display_name) values ('old@example.test','Old'),('local@example.test','Local')");
        jdbc.update(
            "insert into "
                + schema
                + ".user_identities(user_id,provider,provider_user_id) select id,'GOOGLE','prior-uid' from "
                + schema
                + ".users where display_name='Old'");
        jdbc.update(
            "insert into "
                + schema
                + ".user_identities(user_id,provider,provider_user_id,password_hash) select id,'LOCAL',email,'fixture' from "
                + schema
                + ".users where display_name='Local'");
      }
    }
    assertThat(
            jdbc.queryForObject(
                "select count(*) from "
                    + schema
                    + ".users u join "
                    + schema
                    + ".legacy_user_identities i on i.user_id=u.id where u.firebase_uid='prior-uid' or (i.provider='LOCAL' and u.firebase_uid is null)",
                Integer.class))
        .isEqualTo(2);
    assertThat(
            jdbc.queryForObject(
                "select count(*) from "
                    + schema
                    + ".notes where created_date is not null and created_date=updated_date",
                Integer.class))
        .isOne();
    var finalState = config.load();
    finalState.validate();
    assertThat(finalState.info().pending()).isEmpty();
  }
}
