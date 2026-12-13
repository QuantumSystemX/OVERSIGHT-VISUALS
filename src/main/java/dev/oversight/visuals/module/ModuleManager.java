package dev.oversight.visuals.module;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class ModuleManager {
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        String id = module.getId().toLowerCase();
        if (modules.putIfAbsent(id, module) != null) {
            throw new IllegalArgumentException("A module with id '" + id + "' is already registered");
        }
    }

    public Optional<Module> get(String id) {
        return Optional.ofNullable(modules.get(id.toLowerCase()));
    }

    public Collection<Module> getAll() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public Collection<Module> getByCategory(Category category) {
        return modules.values().stream()
                .filter(module -> module.getCategory() == category)
                .toList();
    }

    public void registerDefaults() {
        // Feature modules are added here as their implementations are developed.
    }
}
