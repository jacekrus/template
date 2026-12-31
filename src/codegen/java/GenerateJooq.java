import org.flywaydb.core.Flyway;
import org.jooq.codegen.GenerationTool;
import org.jooq.meta.jaxb.Configuration;
import org.jooq.meta.jaxb.Database;
import org.jooq.meta.jaxb.Generate;
import org.jooq.meta.jaxb.Generator;
import org.jooq.meta.jaxb.Jdbc;
import org.jooq.meta.jaxb.Target;
import org.testcontainers.postgresql.PostgreSQLContainer;

public class GenerateJooq {
  public static void main(String[] args) throws Exception {
    String url = System.getenv("TEMPLATE_DISPOSABLE_JDBC_URL");
    if (url != null) {
      generate(
          url,
          System.getenv("TEMPLATE_DISPOSABLE_DB_USER"),
          System.getenv("TEMPLATE_DISPOSABLE_DB_PASSWORD"));
      return;
    }
    try (var db = new PostgreSQLContainer("postgres:17-alpine")) {
      db.start();
      generate(db.getJdbcUrl(), db.getUsername(), db.getPassword());
    }
  }

  static void generate(String url, String user, String password) throws Exception {
    Flyway.configure()
        .dataSource(url, user, password)
        .locations("filesystem:src/main/resources/db/migration")
        .load()
        .migrate();
    generateModule(url, user, password, "notes", "notes");
    generateModule(url, user, password, "auth", "users");
  }

  static void generateModule(String url, String user, String password, String module, String tables)
      throws Exception {
    GenerationTool.generate(
        new Configuration()
            .withJdbc(new Jdbc().withUrl(url).withUser(user).withPassword(password))
            .withGenerator(
                new Generator()
                    .withDatabase(
                        new Database()
                            .withName("org.jooq.meta.postgres.PostgresDatabase")
                            .withInputSchema("public")
                            .withIncludes(tables))
                    .withGenerate(
                        new Generate()
                            .withRecords(false)
                            .withIndexes(false)
                            .withRelations(false)
                            .withGeneratedAnnotationDate(false))
                    .withTarget(
                        new Target()
                            .withPackageName(
                                "com.example.template." + module + ".internal.generated")
                            .withDirectory("src/generated/jooq"))));
  }
}
