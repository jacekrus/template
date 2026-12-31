---
name: implement-module-feature
description: Implement a use case inside a Spring Modulith application module.
---

Start with the owning module under com.example.template. Keep adapters under internal. Place the transaction on the application service and use its repository interface from the persistence adapter. Expose a module contract only for an actual caller. Exercise the module and layer rules with the Gradle test task.
