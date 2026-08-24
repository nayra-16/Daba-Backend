package com.oseor.daba.config;

import com.oseor.daba.user.entity.Permission;
import com.oseor.daba.user.entity.Role;
import com.oseor.daba.user.entity.User;
import com.oseor.daba.user.repository.PermissionRepository;
import com.oseor.daba.user.repository.RoleRepository;
import com.oseor.daba.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityDataInitializer implements CommandLineRunner {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Initialisation des données de sécurité...");

        // 1. Create all permissions
        createPermissionsIfNotExist();

        // 2. Create all roles
        Role adminRole = createRolesIfNotExist();

        // 3. Create admin user if not exists
        createAdminUserIfNotExist(adminRole);

        // 4. Create specialized production test users
        createTestUsers();

        log.info("Initialisation des données de sécurité terminée !");
    }

    private void createPermissionsIfNotExist() {
        List<String> permissionNames = Arrays.asList(
                // Users
                "USER_READ", "USER_CREATE", "USER_UPDATE", "USER_DELETE",
                // Products
                "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE", "PRODUCT_DELETE",
                // Elevage
                "ELEVAGE_READ", "ELEVAGE_CREATE", "ELEVAGE_UPDATE", "ELEVAGE_DELETE",
                // Production
                "PRODUCTION_READ", "PRODUCTION_CREATE", "PRODUCTION_UPDATE", "PRODUCTION_DELETE",
                // Stock
                "STOCK_READ", "STOCK_CREATE", "STOCK_UPDATE", "STOCK_DELETE",
                // Commercial
                "COMMERCIAL_READ", "COMMERCIAL_CREATE", "COMMERCIAL_UPDATE", "COMMERCIAL_DELETE",
                // Achats
                "ACHATS_READ", "ACHATS_CREATE", "ACHATS_UPDATE", "ACHATS_DELETE",
                // RH
                "RH_READ", "RH_CREATE", "RH_UPDATE", "RH_DELETE",
                // Finances
                "FINANCES_READ", "FINANCES_CREATE", "FINANCES_UPDATE", "FINANCES_DELETE",
                // Reports
                "REPORT_READ", "REPORT_EXPORT",
                // Traceability
                "TRACEABILITY_READ",
                // Notifications
                "NOTIFICATION_READ",
                // Action Center
                "ACTION_CENTER_READ",
                // Administration
                "ADMINISTRATION_ACCESS"
        );

        for (String permissionName : permissionNames) {
            if (!permissionRepository.findByName(permissionName).isPresent()) {
                Permission permission = Permission.builder()
                        .name(permissionName)
                        .description("Permission " + permissionName)
                        .build();
                permissionRepository.save(permission);
                log.info("Permission créée : {}", permissionName);
            }
        }
    }

    private Role createRolesIfNotExist() {
        // Create ADMIN first with all permissions
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> {
                    Set<Permission> allPermissions = new HashSet<>(permissionRepository.findAll());
                    Role role = Role.builder()
                            .name("ADMIN")
                            .description("Administrateur système - Accès complet")
                            .permissions(allPermissions)
                            .build();
                    log.info("Rôle créé : ADMIN");
                    return roleRepository.save(role);
                });

        // Create other roles
        List<String> otherRoles = Arrays.asList(
                "DIRECTEUR", "RESPONSABLE_ELEVAGE", "RESPONSABLE_PRODUCTION",
                "RESPONSABLE_STOCK", "RESPONSABLE_COMMERCIAL", "RESPONSABLE_ACHATS",
                "RESPONSABLE_RH", "RESPONSABLE_FINANCES", "EMPLOYE",
                "RESPONSABLE_ABATTAGE", "RESPONSABLE_DECOUPE", "RESPONSABLE_TRANSFORMATION",
                "RESPONSABLE_CONDITIONNEMENT", "RESPONSABLE_QUALITE"
        );

        for (String roleName : otherRoles) {
            Optional<Role> existingRoleOpt = roleRepository.findByName(roleName);
            if (existingRoleOpt.isEmpty()) {
                Set<Permission> permissions = new HashSet<>();
                
                // Assign Production permissions
                if (roleName.equals("DIRECTEUR") || roleName.equals("RESPONSABLE_PRODUCTION") ||
                    roleName.equals("RESPONSABLE_ABATTAGE") || roleName.equals("RESPONSABLE_DECOUPE") ||
                    roleName.equals("RESPONSABLE_TRANSFORMATION") || roleName.equals("RESPONSABLE_CONDITIONNEMENT") ||
                    roleName.equals("RESPONSABLE_QUALITE")) {
                    permissionRepository.findByName("PRODUCTION_READ").ifPresent(permissions::add);
                    permissionRepository.findByName("PRODUCTION_CREATE").ifPresent(permissions::add);
                    permissionRepository.findByName("PRODUCTION_UPDATE").ifPresent(permissions::add);
                    permissionRepository.findByName("PRODUCTION_DELETE").ifPresent(permissions::add);
                }
                
                Role role = Role.builder()
                        .name(roleName)
                        .description("Rôle " + roleName)
                        .permissions(permissions)
                        .build();
                roleRepository.save(role);
                log.info("Rôle créé : {}", roleName);
            } else {
                // Ensure existing roles get updated with proper production permissions
                if (roleName.equals("DIRECTEUR") || roleName.equals("RESPONSABLE_PRODUCTION") ||
                    roleName.equals("RESPONSABLE_ABATTAGE") || roleName.equals("RESPONSABLE_DECOUPE") ||
                    roleName.equals("RESPONSABLE_TRANSFORMATION") || roleName.equals("RESPONSABLE_CONDITIONNEMENT") ||
                    roleName.equals("RESPONSABLE_QUALITE")) {
                    Role existingRole = existingRoleOpt.get();
                    boolean updated = false;
                    String[] prodPerms = {"PRODUCTION_READ", "PRODUCTION_CREATE", "PRODUCTION_UPDATE", "PRODUCTION_DELETE"};
                    for (String perm : prodPerms) {
                        Optional<Permission> p = permissionRepository.findByName(perm);
                        if (p.isPresent() && !existingRole.getPermissions().contains(p.get())) {
                            existingRole.getPermissions().add(p.get());
                            updated = true;
                        }
                    }
                    if (updated) {
                        roleRepository.save(existingRole);
                        log.info("Permissions de production mises à jour pour le rôle existant : {}", roleName);
                    }
                }
            }
        }

        return adminRole;
    }

    private void createAdminUserIfNotExist(Role adminRole) {
        String adminEmail = "admin@daba.local";

        if (!userRepository.findByEmail(adminEmail).isPresent()) {
            User adminUser = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode("Admin@123"))
                    .firstName("Administrateur")
                    .lastName("DABA")
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .roles(Set.of(adminRole))
                    .build();

            userRepository.save(adminUser);
            log.info("Utilisateur administrateur créé !");
            log.info("Email : {}", adminEmail);
            log.info("Mot de passe : Admin@123");
        } else {
            log.info("Utilisateur administrateur déjà existant");
        }
    }

    private void createTestUsers() {
        createTestUser("production.test@daba.local", "Production@Test123", "Test", "Resp. Production", "RESPONSABLE_PRODUCTION");
        createTestUser("abattage.test@daba.local", "Abattage@Test123", "Test", "Resp. Abattage", "RESPONSABLE_ABATTAGE");
        createTestUser("decoupe.test@daba.local", "Decoupe@Test123", "Test", "Resp. Découpe", "RESPONSABLE_DECOUPE");
        createTestUser("transformation.test@daba.local", "Transformation@Test123", "Test", "Resp. Transfo", "RESPONSABLE_TRANSFORMATION");
        createTestUser("conditionnement.test@daba.local", "Conditionnement@Test123", "Test", "Resp. Condit", "RESPONSABLE_CONDITIONNEMENT");
        createTestUser("qualite.test@daba.local", "Qualite@Test123", "Test", "Resp. Qualité", "RESPONSABLE_QUALITE");
    }

    private void createTestUser(String email, String rawPassword, String firstName, String lastName, String roleName) {
        if (!userRepository.findByEmail(email).isPresent()) {
            roleRepository.findByName(roleName).ifPresent(role -> {
                User testUser = User.builder()
                        .email(email)
                        .password(passwordEncoder.encode(rawPassword))
                        .firstName(firstName)
                        .lastName(lastName)
                        .enabled(true)
                        .accountNonExpired(true)
                        .accountNonLocked(true)
                        .credentialsNonExpired(true)
                        .roles(Set.of(role))
                        .build();
                userRepository.save(testUser);
                log.info("Utilisateur de test créé : {} (Role: {})", email, roleName);
            });
        }
    }
}
