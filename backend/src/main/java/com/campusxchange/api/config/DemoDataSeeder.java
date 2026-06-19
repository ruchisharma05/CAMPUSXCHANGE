package com.campusxchange.api.config;

import com.campusxchange.api.model.Category;
import com.campusxchange.api.model.Listing;
import com.campusxchange.api.model.ListingImage;
import com.campusxchange.api.model.Profile;
import com.campusxchange.api.model.ProfilePhoto;
import com.campusxchange.api.model.User;
import com.campusxchange.api.repository.CategoryRepository;
import com.campusxchange.api.repository.ListingImageRepository;
import com.campusxchange.api.repository.ListingRepository;
import com.campusxchange.api.repository.ProfilePhotoRepository;
import com.campusxchange.api.repository.ProfileRepository;
import com.campusxchange.api.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String DEMO_PASSWORD = "Password@123";

    private final ListingRepository listingRepository;
    private final ListingImageRepository listingImageRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final ProfilePhotoRepository profilePhotoRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(ListingRepository listingRepository,
                          ListingImageRepository listingImageRepository,
                          CategoryRepository categoryRepository,
                          UserRepository userRepository,
                          ProfileRepository profileRepository,
                          ProfilePhotoRepository profilePhotoRepository,
                          PasswordEncoder passwordEncoder) {
        this.listingRepository = listingRepository;
        this.listingImageRepository = listingImageRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.profilePhotoRepository = profilePhotoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (listingRepository.count() > 0) {
            log.info("Demo seeding skipped because listings already exist.");
            return;
        }

        Map<String, Category> categories = seedCategories();
        Map<String, User> users = seedUsers();
        Map<String, Profile> profiles = seedProfiles(users);
        seedProfilePhotos(profiles);
        seedListings(categories, users);

        log.info("Seeded demo users, profiles, photos, categories, listings, and listing images.");
    }

    private Map<String, Category> seedCategories() {
        List<CategorySeed> seeds = List.of(
                new CategorySeed("Electronics", "ITEM"),
                new CategorySeed("Books", "ITEM"),
                new CategorySeed("Furniture", "ITEM"),
                new CategorySeed("Hostel Essentials", "ITEM"),
                new CategorySeed("Cycles", "ITEM"),
                new CategorySeed("Sports", "ITEM"),
                new CategorySeed("Miscellaneous", "ITEM")
        );

        Map<String, Category> categories = new LinkedHashMap<>();
        for (CategorySeed seed : seeds) {
            Category category = categoryRepository.findAll().stream()
                    .filter(existing -> seed.name().equalsIgnoreCase(existing.getName()))
                    .findFirst()
                    .orElseGet(() -> {
                        Category created = new Category();
                        created.setName(seed.name());
                        created.setAppliesTo(seed.appliesTo());
                        return categoryRepository.save(created);
                    });
            categories.put(seed.name(), category);
        }
        return categories;
    }

    private Map<String, User> seedUsers() {
        List<UserSeed> seeds = List.of(
                new UserSeed("riya.sharma@campusxchange.demo", "Riya", "Sharma", "State University", 4.9, "https://picsum.photos/seed/riya-sharma-profile/400/400"),
                new UserSeed("arjun.verma@campusxchange.demo", "Arjun", "Verma", "Tech University", 4.6, "https://picsum.photos/seed/arjun-verma-profile/400/400"),
                new UserSeed("sneha.gupta@campusxchange.demo", "Sneha", "Gupta", "Metro University", 4.8, "https://picsum.photos/seed/sneha-gupta-profile/400/400"),
                new UserSeed("rohan.mehta@campusxchange.demo", "Rohan", "Mehta", "City Engineering College", 4.7, "https://picsum.photos/seed/rohan-mehta-profile/400/400"),
                new UserSeed("priya.kapoor@campusxchange.demo", "Priya", "Kapoor", "South Campus University", 4.9, "https://picsum.photos/seed/priya-kapoor-profile/400/400"),
                new UserSeed("aditya.singh@campusxchange.demo", "Aditya", "Singh", "St. Xavier's College", 4.5, "https://picsum.photos/seed/aditya-singh-profile/400/400"),
                new UserSeed("neha.yadav@campusxchange.demo", "Neha", "Yadav", "Modern Arts University", 4.8, "https://picsum.photos/seed/neha-yadav-profile/400/400"),
                new UserSeed("karan.malhotra@campusxchange.demo", "Karan", "Malhotra", "Tech Valley Institute", 4.4, "https://picsum.photos/seed/karan-malhotra-profile/400/400"),
                new UserSeed("ananya.das@campusxchange.demo", "Ananya", "Das", "Eastern University", 4.7, "https://picsum.photos/seed/ananya-das-profile/400/400"),
                new UserSeed("rahul.jain@campusxchange.demo", "Rahul", "Jain", "National Institute of Technology", 4.6, "https://picsum.photos/seed/rahul-jain-profile/400/400")
        );

        Map<String, User> users = new LinkedHashMap<>();
        LocalDateTime baseTime = LocalDateTime.now().minusDays(7);

        for (int index = 0; index < seeds.size(); index++) {
            UserSeed seed = seeds.get(index);
            User user = userRepository.findByEmail(seed.email())
                    .orElseGet(User::new);
            user.setEmail(seed.email());
            user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
            user.setFirstName(seed.firstName());
            user.setLastName(seed.lastName());
            user.setUniversity(seed.university());
            user.setEmailVerified(true);
            user.setTrustScore(seed.trustScore());
            user.setCreatedAt(baseTime.plusHours(index * 3L));
            user.setLastLogin(baseTime.plusDays(6).plusHours(index));
            user.setShowLocation(true);
            userRepository.save(user);
            users.put(seed.email(), user);
        }

        return users;
    }

    private Map<String, Profile> seedProfiles(Map<String, User> users) {
        List<ProfileSeed> seeds = List.of(
            new ProfileSeed("riya.sharma@campusxchange.demo", "Computer Science", "4th Year", "Selling clean study essentials and old course books.", "Delhi", true),
            new ProfileSeed("arjun.verma@campusxchange.demo", "Information Systems", "3rd Year", "Prefers exchanging gadgets and exam prep material.", "Bengaluru", true),
            new ProfileSeed("sneha.gupta@campusxchange.demo", "Electronics Engineering", "2nd Year", "Keeps a tidy room and buys in bulk for hostel life.", "Pune", true),
            new ProfileSeed("rohan.mehta@campusxchange.demo", "Mechanical Engineering", "5th Year", "Graduating soon and clearing out furniture and books.", "Hyderabad", true),
            new ProfileSeed("priya.kapoor@campusxchange.demo", "Business Analytics", "Postgraduate", "Interested in practical hostel swaps and student deals.", "Mumbai", true),
            new ProfileSeed("aditya.singh@campusxchange.demo", "Electrical Engineering", "1st Year", "Looking for local exchange and quick campus meetups.", "Chennai", true),
            new ProfileSeed("neha.yadav@campusxchange.demo", "Design", "3rd Year", "Has a compact room setup and rotates items every semester.", "Kolkata", true),
            new ProfileSeed("karan.malhotra@campusxchange.demo", "Mathematics", "4th Year", "Keeps books, calculators, and study gear in excellent shape.", "Pune", true),
            new ProfileSeed("ananya.das@campusxchange.demo", "Data Science", "PhD Scholar", "Regularly posts useful hostel and academic items.", "Kolkata", true),
            new ProfileSeed("rahul.jain@campusxchange.demo", "Civil Engineering", "Alumni", "Clearing out sports gear and hostel extras after internships.", "Delhi", true)
        );

        Map<String, Profile> profiles = new LinkedHashMap<>();
        for (ProfileSeed seed : seeds) {
            User user = users.get(seed.email());
            if (user == null) {
                continue;
            }

            Profile profile = profileRepository.findByUserUserId(user.getUserId());
            if (profile == null) {
                profile = new Profile();
                profile.setUser(user);
            }
            profile.setMajor(seed.major());
            profile.setYear(seed.year());
            profile.setBio(seed.bio());
            profile.setLocation(seed.location());
            profile.setLatitude(28.0 + (profiles.size() * 0.1));
            profile.setLongitude(77.0 + (profiles.size() * 0.1));
            profile.setShowLocation(seed.showLocation());
            profileRepository.save(profile);
            profiles.put(seed.email(), profile);
        }

        return profiles;
    }

    private void seedProfilePhotos(Map<String, Profile> profiles) {
        profiles.forEach((email, profile) -> {
            if (!profilePhotoRepository.findByProfile_ProfileId(profile.getProfileId()).isEmpty()) {
                return;
            }

            ProfilePhoto photo = new ProfilePhoto();
            photo.setProfile(profile);
            photo.setPhotoUrl(buildProfilePhotoUrl(email));
            photo.setIsPrimary(true);
            photo.setUploadedAt(LocalDateTime.now().minusDays(6));
            profilePhotoRepository.save(photo);
        });
    }

    private void seedListings(Map<String, Category> categories, Map<String, User> users) {
        List<ListingSeed> seeds = List.of(
                new ListingSeed("riya.sharma@campusxchange.demo", "Logitech Wireless Mouse", "Used for one semester. Excellent condition. Selling because I upgraded to a gaming mouse.", "Electronics", "Like New", "₹650", "Cash preferred", "AVAILABLE", 0, "electronics-logitech-mouse"),
                new ListingSeed("arjun.verma@campusxchange.demo", "HP Mechanical Keyboard", "Purchased last year, barely used. Perfect for hostel study sessions and late-night coding.", "Electronics", "Like New", "₹2,400", "Textbook swap welcome", "AVAILABLE", 1, "electronics-hp-keyboard"),
                new ListingSeed("sneha.gupta@campusxchange.demo", "Dell 24\" Monitor", "Sharp display in great working condition. Ideal for presentations and dual-screen study setups.", "Electronics", "Good", "₹7,200", "Need a tablet stand or books", "AVAILABLE", 1, "electronics-dell-monitor"),
                new ListingSeed("rohan.mehta@campusxchange.demo", "Samsung SSD 512GB", "Fast SATA SSD with plenty of life left. Upgraded my laptop to a larger drive.", "Electronics", "Good", "₹3,200", "Hostel essentials or cash", "PENDING_TRADE", 2, "electronics-samsung-ssd"),
                new ListingSeed("priya.kapoor@campusxchange.demo", "JBL Bluetooth Speaker", "Compact speaker with strong bass. Used mainly for weekend room hangs.", "Electronics", "Like New", "₹3,900", "Cash or cycle accessories", "AVAILABLE", 2, "electronics-jbl-speaker"),
                new ListingSeed("aditya.singh@campusxchange.demo", "Noise Smartwatch", "Bought last semester, barely used. Good battery and fitness tracking features.", "Electronics", "Good", "₹4,500", "Trade for headset or books", "AVAILABLE", 2, "electronics-noise-smartwatch"),
                new ListingSeed("neha.yadav@campusxchange.demo", "HP Calculator", "Reliable scientific calculator for engineering exams. Buttons are crisp and display is clean.", "Electronics", "Good", "₹900", "Need a desk lamp", "AVAILABLE", 3, "electronics-hp-calculator"),

                new ListingSeed("karan.malhotra@campusxchange.demo", "Operating System Concepts", "Good reference copy with a few highlights. Useful for OS assignments and exam prep.", "Books", "Good", "₹550", "Cash preferred", "AVAILABLE", 0, "books-operating-systems"),
                new ListingSeed("ananya.das@campusxchange.demo", "Computer Networks by Tanenbaum", "Classic networking book, kept neatly with minimal notes. Great for end-sem study.", "Books", "Like New", "₹650", "Trade for a backpack", "AVAILABLE", 1, "books-tanenbaum-networks"),
                new ListingSeed("rahul.jain@campusxchange.demo", "Data Structures in C++", "Used for one semester. Excellent condition. Selling because I'm graduating.", "Books", "Good", "₹350", "Looking for sports gear", "AVAILABLE", 1, "books-data-structures-cpp"),
                new ListingSeed("riya.sharma@campusxchange.demo", "DBMS by Korth", "Purchased last year, barely used. Clean copy for database coursework.", "Books", "Like New", "₹700", "Cash preferred", "AVAILABLE", 2, "books-dbms-korth"),
                new ListingSeed("arjun.verma@campusxchange.demo", "Engineering Mathematics", "Perfect for hostel students. Handy formulas and solved examples included.", "Books", "Good", "₹300", "Need stationery items", "AVAILABLE", 2, "books-engineering-mathematics"),
                new ListingSeed("sneha.gupta@campusxchange.demo", "Java Complete Reference", "Well-kept Java reference with useful bookmarks. Great for backend interviews.", "Books", "Good", "₹500", "Textbook exchange welcome", "PENDING_TRADE", 3, "books-java-complete-reference"),
                new ListingSeed("rohan.mehta@campusxchange.demo", "Python Crash Course", "Barely used. Great for quick revision and practical programming sessions.", "Books", "Like New", "₹450", "Cash or monitor stand", "AVAILABLE", 3, "books-python-crash-course"),

                new ListingSeed("priya.kapoor@campusxchange.demo", "Study Table", "Sturdy table with enough space for laptop, books, and a study lamp.", "Furniture", "Good", "₹2,200", "Need a bookshelf", "AVAILABLE", 0, "furniture-study-table"),
                new ListingSeed("aditya.singh@campusxchange.demo", "Office Chair", "Comfortable chair with wheels. Used in a smoke-free room and still solid.", "Furniture", "Good", "₹1,800", "Cash preferred", "AVAILABLE", 1, "furniture-office-chair"),
                new ListingSeed("neha.yadav@campusxchange.demo", "Bean Bag", "Soft bean bag perfect for hostel chill time. Removable cover included.", "Furniture", "Fair", "₹950", "Looking for room decor items", "AVAILABLE", 1, "furniture-bean-bag"),
                new ListingSeed("karan.malhotra@campusxchange.demo", "Bedside Lamp", "Warm light lamp in great condition. Perfect for reading without disturbing roommates.", "Furniture", "Like New", "₹650", "Need a calculator", "AVAILABLE", 2, "furniture-bedside-lamp"),

                new ListingSeed("ananya.das@campusxchange.demo", "Water Bottle", "Insulated bottle that keeps water cool through long lab days. Very convenient for hostel life.", "Hostel Essentials", "Good", "₹250", "Cash preferred", "AVAILABLE", 0, "hostel-water-bottle"),
                new ListingSeed("rahul.jain@campusxchange.demo", "Electric Kettle", "Perfect for hostel students. Works well for tea, noodles, and quick meals.", "Hostel Essentials", "Good", "₹700", "Need a storage box", "AVAILABLE", 0, "hostel-electric-kettle"),
                new ListingSeed("riya.sharma@campusxchange.demo", "Extension Board", "Six-socket extension board with surge protection. Ideal for cramped hostel desks.", "Hostel Essentials", "Like New", "₹450", "Cash preferred", "AVAILABLE", 1, "hostel-extension-board"),
                new ListingSeed("arjun.verma@campusxchange.demo", "Laundry Basket", "Lightweight basket with handles. Perfect for hostel laundry runs.", "Hostel Essentials", "Good", "₹220", "Need stationery", "AVAILABLE", 1, "hostel-laundry-basket"),
                new ListingSeed("sneha.gupta@campusxchange.demo", "Clothes Drying Stand", "Foldable drying stand, barely used and easy to store under the bed.", "Hostel Essentials", "Good", "₹800", "Cash preferred", "PENDING_TRADE", 2, "hostel-drying-stand"),
                new ListingSeed("rohan.mehta@campusxchange.demo", "Storage Box", "Stackable storage box for books, cables, and semester extras.", "Hostel Essentials", "Like New", "₹180", "Looking for a lamp", "AVAILABLE", 2, "hostel-storage-box"),

                new ListingSeed("priya.kapoor@campusxchange.demo", "Hero Sprint Bicycle", "Well-maintained campus cycle with recent brake service. Great for daily classes.", "Cycles", "Good", "₹5,800", "Cash preferred", "AVAILABLE", 3, "cycles-hero-sprint"),
                new ListingSeed("aditya.singh@campusxchange.demo", "Firefox Mountain Bike", "Purchased last year, barely used. Comfortable ride for campus roads and weekend trips.", "Cycles", "Like New", "₹6,700", "Trade for laptop stand", "AVAILABLE", 3, "cycles-firefox-mountain-bike"),

                new ListingSeed("neha.yadav@campusxchange.demo", "Cricket Kit", "Bat, pads, and gloves in good condition. Perfect for inter-college matches.", "Sports", "Good", "₹2,200", "Need dumbbells", "AVAILABLE", 0, "sports-cricket-kit"),
                new ListingSeed("karan.malhotra@campusxchange.demo", "Badminton Racket", "Lightweight racket with a fresh grip. Used only for weekend games.", "Sports", "Like New", "₹900", "Cash preferred", "AVAILABLE", 1, "sports-badminton-racket"),
                new ListingSeed("ananya.das@campusxchange.demo", "Football", "Practically new football, used a few times on the turf. Great for hostel teams.", "Sports", "Good", "₹600", "Need a backpack", "AVAILABLE", 1, "sports-football"),
                new ListingSeed("rahul.jain@campusxchange.demo", "Dumbbells", "Pair of compact dumbbells for dorm workouts. Excellent for quick strength sessions.", "Sports", "Good", "₹1,400", "Cash or cycle accessories", "PENDING_TRADE", 2, "sports-dumbbells"),

                new ListingSeed("riya.sharma@campusxchange.demo", "Scientific Calculator", "Useful for exams and lab work. Buttons and display are in excellent shape.", "Miscellaneous", "Good", "₹750", "Need a desk organizer", "AVAILABLE", 3, "misc-scientific-calculator"),
                new ListingSeed("arjun.verma@campusxchange.demo", "Backpack", "Spacious backpack with multiple compartments. Clean and ready for daily campus use.", "Miscellaneous", "Like New", "₹550", "Cash preferred", "AVAILABLE", 3, "misc-backpack"),
                new ListingSeed("sneha.gupta@campusxchange.demo", "Headphones", "Comfortable over-ear headphones with balanced sound. Good for study and travel.", "Miscellaneous", "Good", "₹1,600", "Need books", "AVAILABLE", 4, "misc-headphones"),
                new ListingSeed("rohan.mehta@campusxchange.demo", "Tablet Stand", "Adjustable stand for reading notes, attending classes, or recording lectures.", "Miscellaneous", "Like New", "₹420", "Cash preferred", "AVAILABLE", 4, "misc-tablet-stand"),
                new ListingSeed("priya.kapoor@campusxchange.demo", "Desk Organizer", "Keeps pens, chargers, and notes tidy on a cramped hostel desk.", "Miscellaneous", "New", "₹300", "Need a water bottle", "AVAILABLE", 5, "misc-desk-organizer")
        );

        for (ListingSeed seed : seeds) {
            User owner = users.get(seed.ownerEmail());
            Category category = categories.get(seed.categoryName());
            if (owner == null || category == null) {
                continue;
            }

            Listing listing = new Listing();
            listing.setOwner(owner);
            listing.setTitle(seed.title());
            listing.setDescription(seed.description());
            listing.setType("ITEM");
            listing.setCategory(category);
            listing.setCondition(seed.condition());
            listing.setEstimatedValueTag(seed.priceTag());
            listing.setDesiredExchange(seed.desiredExchange());
            listing.setStatus(seed.status());

            LocalDateTime created = LocalDateTime.now().minusDays(seed.daysAgo()).minusHours(2L * seed.daysAgo());
            listing.setCreatedAt(created);
            listing.setUpdatedAt(created.plusHours(2));

            Listing saved = listingRepository.save(listing);
            seedListingImage(saved, seed.imageSeed());
        }
    }

    private void seedListingImage(Listing listing, String imageSeed) {
        if (!listingImageRepository.findByListingIdOrderBySortOrderAscIdAsc(listing.getId()).isEmpty()) {
            return;
        }

        ListingImage image = new ListingImage();
        image.setListing(listing);
        image.setImageName(slugify(listing.getTitle()) + ".svg");
        image.setImageType("image/svg+xml");
        image.setSortOrder(0);
        image.setImageData(buildListingSvg(listing.getTitle(), imageSeed));
        listingImageRepository.save(image);
    }

    private byte[] buildListingSvg(String title, String seed) {
        String background = switch (Math.abs(seed.hashCode()) % 6) {
            case 0 -> "#0f172a";
            case 1 -> "#1d4ed8";
            case 2 -> "#047857";
            case 3 -> "#b45309";
            case 4 -> "#7c3aed";
            default -> "#be123c";
        };

        String text = escapeXml(title.length() > 36 ? title.substring(0, 36) + "..." : title);
        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg" width="900" height="600" viewBox="0 0 900 600">
                  <defs>
                    <linearGradient id="g" x1="0" x2="1" y1="0" y2="1">
                      <stop offset="0%%" stop-color="%s"/>
                      <stop offset="100%%" stop-color="#111827"/>
                    </linearGradient>
                  </defs>
                  <rect width="900" height="600" fill="url(#g)"/>
                  <circle cx="150" cy="120" r="70" fill="rgba(255,255,255,0.10)"/>
                  <circle cx="760" cy="470" r="110" fill="rgba(255,255,255,0.08)"/>
                  <rect x="85" y="385" width="730" height="120" rx="28" fill="rgba(255,255,255,0.12)"/>
                  <text x="85" y="435" fill="#ffffff" font-family="Arial, sans-serif" font-size="46" font-weight="700">%s</text>
                  <text x="85" y="485" fill="#e5e7eb" font-family="Arial, sans-serif" font-size="24">CampusXchange demo listing</text>
                </svg>
                """.formatted(background, text);
        return svg.getBytes(StandardCharsets.UTF_8);
    }

    private String buildProfilePhotoUrl(String email) {
        return "https://picsum.photos/seed/" + slugify(email) + "/400/400";
    }

    private String slugify(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private String escapeXml(String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private record CategorySeed(String name, String appliesTo) {}

    private record UserSeed(String email, String firstName, String lastName, String university, double trustScore,
                            String profilePhotoUrl) {}

    private record ProfileSeed(String email, String major, String year, String bio, String location, boolean showLocation) {}

    private record ListingSeed(String ownerEmail, String title, String description, String categoryName,
                               String condition, String priceTag, String desiredExchange, String status,
                               int daysAgo, String imageSeed) {}
}
