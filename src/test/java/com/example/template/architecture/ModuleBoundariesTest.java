package com.example.template.architecture;

import com.example.template.TemplateApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleBoundariesTest {
  @Test
  void verifiesModules() {
    var modules = ApplicationModules.of(TemplateApplication.class);
    modules.getModuleByName("notes").orElseThrow();
    modules.getModuleByName("auth").orElseThrow();
    modules.getModuleByName("shared").orElseThrow();
    modules.verify();
  }
}
