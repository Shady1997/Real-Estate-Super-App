package com.realestate.seed;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.realestate.applications.entity.RentalApplication;
import com.realestate.applications.enums.ApplicationStatus;
import com.realestate.applications.repository.RentalApplicationRepository;
import com.realestate.auth.entity.User;
import com.realestate.auth.enums.KycStatus;
import com.realestate.auth.enums.UserRole;
import com.realestate.auth.repository.UserRepository;
import com.realestate.leases.entity.Lease;
import com.realestate.leases.enums.LeaseStatus;
import com.realestate.leases.repository.LeaseRepository;
import com.realestate.listings.entity.Listing;
import com.realestate.listings.entity.ListingMedia;
import com.realestate.listings.enums.ListingStatus;
import com.realestate.listings.enums.ListingType;
import com.realestate.listings.enums.PropertyType;
import com.realestate.listings.repository.ListingMediaRepository;
import com.realestate.listings.repository.ListingRepository;
import com.realestate.maintenance.entity.MaintenanceTicket;
import com.realestate.maintenance.enums.MaintenancePriority;
import com.realestate.maintenance.enums.MaintenanceStatus;
import com.realestate.maintenance.repository.MaintenanceRepository;
import com.realestate.payments.entity.Payment;
import com.realestate.payments.enums.PaymentMethod;
import com.realestate.payments.enums.PaymentStatus;
import com.realestate.payments.repository.PaymentRepository;
import com.realestate.virtualtours.entity.VirtualTour;
import com.realestate.virtualtours.repository.VirtualTourRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final ListingMediaRepository listingMediaRepository;
    private final RentalApplicationRepository applicationRepository;
    private final VirtualTourRepository virtualTourRepository;
    private final LeaseRepository leaseRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    private static final Random RANDOM = new Random(12345);

    private static final String[] CITIES_KSA = {"Riyadh", "Jeddah", "Mecca", "Medina", "Dammam"};
    private static final String[] CITIES_UAE = {"Dubai", "Abu Dhabi", "Sharjah", "Ajman"};
    private static final String[] CITIES_EGY = {"Cairo", "Alexandria", "Giza", "Luxor"};

    private static final String[] NEIGHBORHOODS_AR = {
            "حي الملك فهد", "حي العليا", "حي النخيل", "حي الربوة", "حي الياسمين"
    };

    private static final String[] NAMES_AR = {
            "أحمد محمد", "فاطمة علي", "محمد حسن", "سارة خالد", "عبدالله أحمد",
            "نورة سعد", "خالد عبدالعزيز", "مريم حسين", "سعد محمد", "ريم فهد"
    };

    private static final String[] NAMES_EN = {
            "Ahmed Mohammed", "Fatima Ali", "Mohammed Hassan", "Sarah Khalid", "Abdullah Ahmed",
            "Noura Saad", "Khaled Abdulaziz", "Maryam Hussein", "Saad Mohammed", "Reem Fahad"
    };

    @Override
    public void run(String... args) throws Exception {
        log.info("🌱 Starting data seeding with 100 records...");

        List<User> users = seedUsers(20);
        List<Listing> listings = seedListings(users, 25);
        List<RentalApplication> applications = seedApplications(users, listings, 15);
        List<VirtualTour> tours = seedVirtualTours(listings, 10);
        List<Lease> leases = seedLeases(users, listings, 10);
        List<MaintenanceTicket> maintenance = seedMaintenance(users, listings, 10);
        List<Payment> payments = seedPayments(users, 10);

        log.info("✅ Data seeding completed!");
        log.info("📊 Summary:");
        log.info("   Users: {}", users.size());
        log.info("   Listings: {}", listings.size());
        log.info("   Applications: {}", applications.size());
        log.info("   Virtual Tours: {}", tours.size());
        log.info("   Leases: {}", leases.size());
        log.info("   Maintenance: {}", maintenance.size());
        log.info("   Payments: {}", payments.size());

        // Export all fixtures to JSON
        exportFixtures(users, listings, applications, tours, leases, maintenance, payments);

        // Generate seed report
        generateSeedReport(users.size(), listings.size(), applications.size(),
                tours.size(), leases.size(), maintenance.size(), payments.size());
    }

    private List<User> seedUsers(int count) {
        List<User> users = new ArrayList<>();
        UserRole[] roles = UserRole.values();

        for (int i = 0; i < count; i++) {
            String name = i % 2 == 0 ? NAMES_EN[i % NAMES_EN.length] : NAMES_AR[i % NAMES_AR.length];
            String email = "user" + i + "@realestate.com";

            String city = getRandomCity();
            String country = getCurrencyForCity(city).equals("SAR") ? "Saudi Arabia" :
                    getCurrencyForCity(city).equals("AED") ? "UAE" : "Egypt";

            User user = User.builder()
                    .fullName(name)
                    .email(email)
                    .password(passwordEncoder.encode("password123"))
                    .phoneNumber(generatePhoneNumber())
                    .role(roles[RANDOM.nextInt(roles.length)])
                    .kycStatus(RANDOM.nextDouble() < 0.8 ? KycStatus.APPROVED : KycStatus.PENDING)
                    .nationalId("ID" + String.format("%08d", RANDOM.nextInt(100000000)))
                    .address(NEIGHBORHOODS_AR[RANDOM.nextInt(NEIGHBORHOODS_AR.length)])
                    .city(city)
                    .country(country)
                    .build();

            users.add(userRepository.save(user));
        }

        return users;
    }

    private List<Listing> seedListings(List<User> users, int count) {
        List<Listing> listings = new ArrayList<>();
        List<User> landlords = users.stream()
                .filter(u -> u.getRole() == UserRole.LANDLORD || u.getRole() == UserRole.ADMIN)
                .toList();

        if (landlords.isEmpty()) {
            landlords = List.of(users.get(0));
        }

        PropertyType[] propTypes = PropertyType.values();
        ListingType[] listTypes = ListingType.values();

        for (int i = 0; i < count; i++) {
            User landlord = landlords.get(RANDOM.nextInt(landlords.size()));
            String city = getRandomCity();
            String currency = getCurrencyForCity(city);

            Listing listing = Listing.builder()
                    .landlord(landlord)
                    .title(generateListingTitle(i))
                    .description(generateDescription())
                    .descriptionArabic(generateDescriptionArabic())
                    .propertyType(propTypes[RANDOM.nextInt(propTypes.length)])
                    .listingType(listTypes[RANDOM.nextInt(listTypes.length)])
                    .status(ListingStatus.ACTIVE)
                    .price(generatePrice(currency))
                    .currency(currency)
                    .bedrooms(RANDOM.nextInt(5) + 1)
                    .bathrooms(RANDOM.nextInt(4) + 1)
                    .area(BigDecimal.valueOf(50 + RANDOM.nextInt(450)))
                    .areaUnit("sqm")
                    .city(city)
                    .neighborhood(NEIGHBORHOODS_AR[RANDOM.nextInt(NEIGHBORHOODS_AR.length)])
                    .address(generateAddress())
                    .country(landlord.getCountry())
                    .views(RANDOM.nextInt(500))
                    .build();

            listing = listingRepository.save(listing);

            // Add media
            for (int j = 0; j < RANDOM.nextInt(5) + 1; j++) {
                ListingMedia media = ListingMedia.builder()
                        .listing(listing)
                        .url("https://mock-s3.realestate.com/listings/" + listing.getId() + "/img" + j + ".jpg")
                        .mediaType("image/jpeg")
                        .displayOrder(j)
                        .build();
                listingMediaRepository.save(media);
                listing.getMedia().add(media);
            }

            listings.add(listing);
        }

        return listings;
    }

    private List<RentalApplication> seedApplications(List<User> users, List<Listing> listings, int count) {
        List<RentalApplication> applications = new ArrayList<>();
        List<User> tenants = users.stream()
                .filter(u -> u.getRole() == UserRole.TENANT)
                .toList();

        if (tenants.isEmpty()) {
            tenants = users.subList(0, Math.min(5, users.size()));
        }

        ApplicationStatus[] statuses = ApplicationStatus.values();

        for (int i = 0; i < count; i++) {
            User tenant = tenants.get(RANDOM.nextInt(tenants.size()));
            Listing listing = listings.get(RANDOM.nextInt(listings.size()));

            RentalApplication app = RentalApplication.builder()
                    .listing(listing)
                    .applicant(tenant)
                    .status(statuses[RANDOM.nextInt(statuses.length)])
                    .moveInDate(LocalDate.now().plusDays(RANDOM.nextInt(90)))
                    .leaseDurationMonths(6 + RANDOM.nextInt(19))
                    .employmentStatus(RANDOM.nextBoolean() ? "Employed" : "Self-Employed")
                    .monthlyIncome(BigDecimal.valueOf(3000 + RANDOM.nextInt(17000)))
                    .employerName("Company " + (i + 1))
                    .message("I am interested in renting this property.")
                    .build();

            applications.add(applicationRepository.save(app));
        }

        return applications;
    }

    private List<VirtualTour> seedVirtualTours(List<Listing> listings, int count) {
        List<VirtualTour> tours = new ArrayList<>();

        for (int i = 0; i < count && i < listings.size(); i++) {
            Listing listing = listings.get(i);

            VirtualTour tour = VirtualTour.builder()
                    .listing(listing)
                    .tourUrl("https://mock-3dtours.realestate.com/tours/" + UUID.randomUUID() + "/view")
                    .thumbnailUrl("https://mock-3dtours.realestate.com/tours/" + UUID.randomUUID() + "/thumb.jpg")
                    .tourType("360_PANORAMA")
                    .duration(300 + RANDOM.nextInt(300))
                    .views(RANDOM.nextInt(200))
                    .build();

            tours.add(virtualTourRepository.save(tour));
        }

        return tours;
    }

    private List<Lease> seedLeases(List<User> users, List<Listing> listings, int count) {
        List<Lease> leases = new ArrayList<>();
        List<User> tenants = users.stream()
                .filter(u -> u.getRole() == UserRole.TENANT)
                .toList();

        if (tenants.isEmpty()) {
            tenants = users.subList(0, Math.min(5, users.size()));
        }

        LeaseStatus[] statuses = LeaseStatus.values();

        for (int i = 0; i < count && i < listings.size(); i++) {
            Listing listing = listings.get(i);
            User tenant = tenants.get(RANDOM.nextInt(tenants.size()));

            LocalDate startDate = LocalDate.now().minusDays(RANDOM.nextInt(365));
            LocalDate endDate = startDate.plusMonths(12);

            Lease lease = Lease.builder()
                    .listing(listing)
                    .tenant(tenant)
                    .landlord(listing.getLandlord())
                    .startDate(startDate)
                    .endDate(endDate)
                    .monthlyRent(listing.getPrice())
                    .securityDeposit(listing.getPrice().multiply(BigDecimal.valueOf(2)))
                    .status(statuses[RANDOM.nextInt(statuses.length)])
                    .terms("Standard lease terms and conditions apply.")
                    .landlordSigned(RANDOM.nextBoolean())
                    .tenantSigned(RANDOM.nextBoolean())
                    .build();

            if (lease.getLandlordSigned()) {
                lease.setLandlordSignedAt(LocalDateTime.now().minusDays(RANDOM.nextInt(30)));
            }
            if (lease.getTenantSigned()) {
                lease.setTenantSignedAt(LocalDateTime.now().minusDays(RANDOM.nextInt(30)));
            }

            leases.add(leaseRepository.save(lease));
        }

        return leases;
    }

    private List<MaintenanceTicket> seedMaintenance(List<User> users, List<Listing> listings, int count) {
        List<MaintenanceTicket> tickets = new ArrayList<>();
        MaintenanceStatus[] statuses = MaintenanceStatus.values();
        MaintenancePriority[] priorities = MaintenancePriority.values();

        String[] categories = {"Plumbing", "Electrical", "HVAC", "Appliance", "General"};
        String[] titles = {"Leaking faucet", "AC not working", "Broken window", "Door lock issue", "Paint peeling"};

        for (int i = 0; i < count && i < listings.size(); i++) {
            Listing listing = listings.get(i);
            User reporter = users.get(RANDOM.nextInt(users.size()));

            MaintenanceTicket ticket = MaintenanceTicket.builder()
                    .listing(listing)
                    .reportedBy(reporter)
                    .title(titles[RANDOM.nextInt(titles.length)])
                    .description("Maintenance required for the property.")
                    .status(statuses[RANDOM.nextInt(statuses.length)])
                    .priority(priorities[RANDOM.nextInt(priorities.length)])
                    .category(categories[RANDOM.nextInt(categories.length)])
                    .build();

            if (ticket.getStatus() == MaintenanceStatus.RESOLVED) {
                ticket.setResolvedAt(LocalDateTime.now().minusDays(RANDOM.nextInt(30)));
            }

            tickets.add(maintenanceRepository.save(ticket));
        }

        return tickets;
    }

    private List<Payment> seedPayments(List<User> users, int count) {
        List<Payment> payments = new ArrayList<>();
        PaymentStatus[] statuses = PaymentStatus.values();
        PaymentMethod[] methods = PaymentMethod.values();

        for (int i = 0; i < count; i++) {
            User user = users.get(RANDOM.nextInt(users.size()));
            String currency = getCurrencyForCity(user.getCity());

            Payment payment = Payment.builder()
                    .user(user)
                    .amount(generatePrice(currency))
                    .currency(currency)
                    .status(statuses[RANDOM.nextInt(statuses.length)])
                    .method(methods[RANDOM.nextInt(methods.length)])
                    .transactionId("MOCK_TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                    .description("Rent payment")
                    .build();

            if (payment.getStatus() == PaymentStatus.COMPLETED) {
                payment.setCompletedAt(LocalDateTime.now().minusDays(RANDOM.nextInt(30)));
            }

            payments.add(paymentRepository.save(payment));
        }

        return payments;
    }

    // Helper methods
    private String getRandomCity() {
        int type = RANDOM.nextInt(3);
        return switch (type) {
            case 0 -> CITIES_KSA[RANDOM.nextInt(CITIES_KSA.length)];
            case 1 -> CITIES_UAE[RANDOM.nextInt(CITIES_UAE.length)];
            default -> CITIES_EGY[RANDOM.nextInt(CITIES_EGY.length)];
        };
    }

    private String getCurrencyForCity(String city) {
        for (String c : CITIES_KSA) if (c.equals(city)) return "SAR";
        for (String c : CITIES_UAE) if (c.equals(city)) return "AED";
        return "EGP";
    }

    private BigDecimal generatePrice(String currency) {
        return switch (currency) {
            case "SAR" -> BigDecimal.valueOf(1000 + RANDOM.nextInt(19000));
            case "AED" -> BigDecimal.valueOf(2000 + RANDOM.nextInt(28000));
            default -> BigDecimal.valueOf(5000 + RANDOM.nextInt(45000));
        };
    }

    private String generatePhoneNumber() {
        return "+9665" + String.format("%08d", RANDOM.nextInt(100000000));
    }

    private String generateListingTitle(int index) {
        String[] types = {"Luxury", "Modern", "Spacious", "Cozy", "Elegant"};
        return types[RANDOM.nextInt(types.length)] + " Property #" + (index + 1);
    }

    private String generateDescription() {
        return "Beautiful property with modern amenities, close to schools and shopping centers.";
    }

    private String generateDescriptionArabic() {
        return "عقار جميل مع وسائل الراحة الحديثة، قريب من المدارس ومراكز التسوق.";
    }

    private String generateAddress() {
        return "Building " + (RANDOM.nextInt(100) + 1) + ", Street " + (RANDOM.nextInt(50) + 1);
    }

    private void exportFixtures(List<User> users, List<Listing> listings,
                                List<RentalApplication> applications, List<VirtualTour> tours,
                                List<Lease> leases, List<MaintenanceTicket> maintenance,
                                List<Payment> payments) {
        try {
            Map<String, Object> fixtures = new HashMap<>();
            fixtures.put("users", users);
            fixtures.put("listings", listings);
            fixtures.put("applications", applications);
            fixtures.put("virtualTours", tours);
            fixtures.put("leases", leases);
            fixtures.put("maintenance", maintenance);
            fixtures.put("payments", payments);

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            File outputDir = new File("db/fixtures");
            outputDir.mkdirs();

            File outputFile = new File(outputDir, "all_fixtures.json");
            mapper.writerWithDefaultPrettyPrinter().writeValue(outputFile, fixtures);

            log.info("📁 Fixtures exported to: {}", outputFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("Failed to export fixtures", e);
        }
    }

    private void generateSeedReport(int users, int listings, int apps, int tours,
                                    int leases, int maintenance, int payments) {
        try {
            StringBuilder report = new StringBuilder();
            report.append("# Data Seed Report\n\n");
            report.append("**Generated:** ").append(LocalDateTime.now()).append("\n\n");
            report.append("## Summary\n\n");
            report.append("| Table | Count |\n");
            report.append("|-------|-------|\n");
            report.append("| Users | ").append(users).append(" |\n");
            report.append("| Listings | ").append(listings).append(" |\n");
            report.append("| Applications | ").append(apps).append(" |\n");
            report.append("| Virtual Tours | ").append(tours).append(" |\n");
            report.append("| Leases | ").append(leases).append(" |\n");
            report.append("| Maintenance | ").append(maintenance).append(" |\n");
            report.append("| Payments | ").append(payments).append(" |\n");
            report.append("| **TOTAL** | **").append(users + listings + apps + tours + leases + maintenance + payments).append("** |\n\n");
            report.append("## Notes\n\n");
            report.append("- All data generated with deterministic seed (12345)\n");
            report.append("- Includes Arabic and English text\n");
            report.append("- Supports KSA/UAE/Egypt regions with proper currencies\n");
            report.append("- All phone numbers in E.164 format\n");

            File reportFile = new File("SEED_REPORT.md");
            java.nio.file.Files.writeString(reportFile.toPath(), report.toString());

            log.info("📊 Seed report generated: {}", reportFile.getAbsolutePath());
        } catch (Exception e) {
            log.error("Failed to generate seed report", e);
        }
    }
}