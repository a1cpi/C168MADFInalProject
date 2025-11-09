package com.c168.madproject;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private SearchSuggestionAdapter adapter;
    private List<String> allSuggestions = new ArrayList<>(Arrays.asList(
            // Categories
            "Tops", "Bottoms", "Dresses", "Outerwear", "Activewear", "Loungewear", "Shoes", "Accessories", "Swimwear", "Intimates", "Sleepwear", "Ethnicwear", "Workwear", "Uniforms", "Maternity", "Plus Size", "Petite", "Tall", "Suits", "Formalwear", "Occasionwear", "Festivalwear", "Resortwear", "Beachwear", "Streetwear", "Techwear", "Athleisure", "Luxe", "Vintage", "Sustainable", "Footwear Care", "Jewelry", "Bags & Luggage", "Hats & Headwear", "Eyewear", "Watches", "Socks & Hosiery", "Belts", "Gloves & Scarves", "Hair Accessories",

            // Tops
            "Crewneck T-Shirt", "V-Neck T-Shirt", "Oversized T-Shirt", "Graphic T-Shirt", "Polo Shirt", "Henley Shirt", "Oxford Button-Down", "Dress Shirt", "Flannel Shirt", "Chambray Shirt", "Rugby Shirt", "Baseball Tee", "Tank Top", "Muscle Tank", "Camisole", "Tube Top", "Bandeau Top", "Crop Top", "Baby Tee", "Tunic Top", "Peplum Top", "Wrap Top", "Corset Top", "Bustier Top", "Bodysuit", "Mock Neck Top", "Turtleneck", "Longline Top", "Lace Top", "Mesh Top", "Sequin Top", "Satin Blouse", "Silk Blouse", "Ruffle Blouse", "Tie-Front Blouse", "Halter Top", "Off-Shoulder Top", "One-Shoulder Top", "Cold-Shoulder Top", "Cardigan", "Sweater", "Cable-Knit Sweater", "Sweater Vest", "Hoodie", "Zip Hoodie", "Quarter-Zip",

            // Bottoms
            "Straight Jeans", "Slim Jeans", "Skinny Jeans", "Relaxed Jeans", "Wide-Leg Jeans", "Bootcut Jeans", "Flare Jeans", "Mom Jeans", "Dad Jeans", "Boyfriend Jeans", "Barrel Jeans", "Carpenter Jeans", "Cargo Pants", "Chino Pants", "Dress Trousers", "Pleated Trousers", "Joggers", "Sweatpants", "Track Pants", "Parachute Pants", "Palazzo Pants", "Culottes", "Leggings", "Flare Leggings", "Yoga Pants", "Biker Shorts", "Running Shorts", "Training Shorts", "Cargo Shorts", "Denim Shorts", "Bermuda Shorts", "Paperbag Shorts", "Skort", "Mini Skirt", "Midi Skirt", "Maxi Skirt", "Pencil Skirt", "A-Line Skirt", "Pleated Skirt", "Wrap Skirt", "Slip Skirt", "Tennis Skirt", "Tulle Skirt", "Overalls", "Dungarees", "Jumpsuit", "Romper",

            // Dresses
            "T-Shirt Dress", "Shift Dress", "Sheath Dress", "A-Line Dress", "Fit-and-Flare Dress", "Wrap Dress", "Slip Dress", "Shirt Dress", "Bodycon Dress", "Bandage Dress", "Empire Waist Dress", "Babydoll Dress", "Smocked Dress", "Tiered Dress", "Sundress", "Sweater Dress", "Maxi Dress", "Midi Dress", "Mini Dress", "Halter Dress", "Off-Shoulder Dress", "One-Shoulder Dress", "Cowl-Neck Dress", "Peplum Dress", "Kaftan Dress", "Pinafore Dress", "Tunic Dress", "Ball Gown", "Mermaid Gown", "Evening Gown", "Cocktail Dress", "Slip Gown", "Sequin Dress", "Lace Dress", "Satin Dress", "Saree Gown", "Qipao/Cheongsam", "Kurti Dress", "Pinafore Skirt Dress", "Boho Maxi Dress",

            // Outerwear
            "Denim Jacket", "Leather Jacket", "Moto Jacket", "Biker Jacket", "Bomber Jacket", "Varsity Jacket", "Coach Jacket", "Track Jacket", "Windbreaker", "Rain Jacket", "Trench Coat", "Mac Coat", "Peacoat", "Duffle Coat", "Parka", "Anorak", "Puffer Jacket", "Down Jacket", "Quilted Jacket", "Gilet/Vest", "Fleece Jacket", "Sherpa Jacket", "Field Jacket", "Chore Coat", "Blazer (Single-Breasted)", "Blazer (Double-Breasted)", "Suit Jacket", "Overcoat", "Topcoat", "Car Coat", "Cape", "Poncho", "Shacket", "Cardi-Coat", "Ski Jacket", "Softshell Jacket", "Hardshell Jacket", "Rain Poncho", "Waxed Jacket", "Harrington Jacket",

            // Activewear
            "Performance T-Shirt", "Compression Top", "Long-Sleeve Base Layer", "Racerback Tank", "Sports Bra (Low Impact)", "Sports Bra (Medium Impact)", "Sports Bra (High Impact)", "Longline Sports Bra", "Cycling Jersey", "Bib Shorts", "Run Tights", "Compression Tights", "7/8 Leggings", "Full-Length Leggings", "Tearaway Pants", "Warm-Up Jacket", "Training Hoodie", "Quarter-Zip Top", "Rain Shell", "Hiking Pants", "Hiking Shorts", "UV Sun Shirt", "Golf Polo", "Golf Shorts", "Rash Guard", "Boardshorts", "Swim Trunks", "Wetsuit", "Leotard", "Unitard",

            // Loungewear & Sleepwear
            "Pajama Top", "Pajama Pants", "Sleep Shirt", "Nightgown", "Robe", "Bathrobe", "Kimono Robe", "Dressing Gown", "Lounge Shorts", "Lounge Pants", "House Dress", "Onesie", "Lounge Jumpsuit", "Thermal Top", "Thermal Pants", "Bralette", "Lounge Bra", "Boxer Shorts", "Fleece Set", "Knit Set", "Ribbed Lounge Pants", "Terry Set", "Velour Tracksuit", "Night Robe", "Chemise",

            // Shoes
            "Running Sneakers", "Training Sneakers", "Basketball Sneakers", "Tennis Sneakers", "Skate Shoes", "Trail Running Shoes", "Hiking Shoes", "Lifestyle Sneakers", "Chunky Sneakers", "Dad Sneakers", "Minimal Sneakers", "Slip-On Sneakers", "High-Top Sneakers", "Low-Top Sneakers", "Platform Sneakers", "Oxfords", "Derbies", "Brogues", "Loafers", "Penny Loafers", "Tassel Loafers", "Monk-Strap Shoes", "Ballet Flats", "Mary Janes", "Pumps", "Stilettos", "Block Heels", "Kitten Heels", "Wedge Heels", "Espadrilles", "Mules", "Clogs", "Slingbacks", "Slides", "Sport Sandals", "Gladiator Sandals", "Flip-Flops", "Fisherman Sandals", "Huaraches", "Boat Shoes", "Chelsea Boots", "Chukka Boots", "Desert Boots", "Combat Boots", "Engineer Boots", "Biker Boots", "Work Boots", "Ankle Boots", "Knee-High Boots", "Over-the-Knee Boots", "Rain Boots", "Duck Boots", "Snow Boots", "Hiking Boots", "Western Boots", "House Slippers", "Shearling Slippers", "Crocs",

            // Accessories
            "Baseball Cap", "Dad Cap", "Trucker Cap", "Snapback", "Beanie", "Beret", "Bucket Hat", "Sun Hat", "Visor", "Fedora", "Trilby", "Panama Hat", "Boater Hat", "Cowboy Hat", "Headband", "Hair Clip", "Scrunchie", "Bandana", "Square Scarf", "Blanket Scarf", "Neck Warmer", "Gloves", "Mittens", "Leather Gloves", "Fingerless Gloves", "Belt (Leather)", "Belt (Canvas)", "Chain Belt", "Corset Belt", "Necktie", "Bow Tie", "Bolo Tie", "Suspenders", "Sunglasses (Aviator)", "Sunglasses (Wayfarer)", "Sunglasses (Round)", "Sunglasses (Cat-Eye)", "Sunglasses (Shield)", "Sunglasses (Rectangular)", "Watch (Analog)", "Watch (Digital)", "Smartwatch", "Necklace", "Pendant", "Chain", "Choker", "Bracelet", "Cuff", "Bangle", "Anklet", "Earrings (Stud)", "Earrings (Hoop)", "Earrings (Drop)", "Rings", "Signet Ring", "Stacking Rings", "Backpack", "Daypack", "Rucksack", "Tote Bag", "Shoulder Bag", "Crossbody Bag", "Messenger Bag", "Satchel", "Hobo Bag", "Bucket Bag", "Belt Bag", "Sling Bag", "Duffel Bag", "Weekender", "Briefcase", "Laptop Sleeve", "Camera Bag", "Gym Bag", "Wallet", "Cardholder", "Keychain", "Lanyard", "Umbrella", "Socks (Crew)", "Socks (Ankle)", "Socks (No-Show)", "Compression Socks", "Tights", "Stockings", "Leg Warmers",

            // Styles
            "Retro", "Y2K", "Bohemian", "Maximalist", "Normcore", "Cottagecore", "Dark Academia", "Light Academia", "Preppy", "Grunge", "Punk", "Goth", "E-Girl", "E-Boy", "Indie Sleaze", "Quiet Luxury", "Old Money", "Smart Casual", "Black-Tie", "Resort", "Vacation", "Tropical", "Safari", "Western", "Biker", "Military", "Heritage", "Mod", "Avant-Garde", "Deconstructed", "Androgynous", "Gender-Fluid", "Modest", "Kawaii", "Harajuku", "Hip-Hop", "Trap-Inspired", "K-Pop-Inspired", "Clubwear", "Partywear", "Festival", "Rave", "Cyberpunk", "Futuristic", "Dystopian", "Eco-Friendly", "Upcycled", "Monochrome", "Colorblock", "Layered",

            // Colors
            "Ivory", "Cream", "Tan", "Camel", "Taupe", "Chocolate", "Espresso", "Mocha", "Charcoal", "Slate", "Gunmetal", "Rose Gold", "Bronze", "Copper", "Crimson", "Scarlet", "Burgundy", "Maroon", "Blush", "Rose", "Dusty Rose", "Fuchsia", "Hot Pink", "Magenta", "Mauve", "Lavender", "Lilac", "Violet", "Plum", "Eggplant", "Navy", "Cobalt", "Royal Blue", "Sky Blue", "Baby Blue", "Turquoise", "Aqua", "Emerald", "Forest Green", "Olive", "Sage", "Mint", "Khaki", "Chartreuse", "Mustard", "Lemon", "Ochre", "Coral", "Peach", "Apricot", "Tangerine", "Burnt Orange", "Neon Green", "Neon Pink", "Neon Yellow", "Pastel Pink", "Pastel Blue", "Pastel Green", "Jewel Tones",

            // Patterns
            "Solid", "Stripes", "Pinstripe", "Breton Stripe", "Plaid", "Tartan", "Gingham", "Madras", "Houndstooth", "Herringbone", "Windowpane", "Graph Check", "Polka Dot", "Floral", "Ditzy Floral", "Tropical Floral", "Paisley", "Geometric", "Chevron", "Argyle", "Ikat", "Damask", "Toile", "Camouflage", "Digital Camo", "Animal Print (Leopard)", "Animal Print (Zebra)", "Animal Print (Snake)", "Animal Print (Tiger)", "Cow Print", "Tie-Dye", "Ombre", "Marble", "Speckled", "Melange", "Heathered", "Jacquard", "Brocade", "Moire", "Seersucker", "Waffle", "Ribbed", "Quilted", "Pleated", "Ruched", "Smocked", "Embroidered", "Appliqué", "Eyelet", "Burnout", "Foil Print", "Glitter", "Sequins",

            // Materials
            "Organic Cotton", "Pima Cotton", "Supima Cotton", "Hemp", "Bamboo", "Ramie", "Charmeuse", "Chiffon", "Georgette", "Organza", "Merino Wool", "Cashmere", "Mohair", "Alpaca", "Angora", "Camel Hair", "Twill", "Gabardine", "Ripstop", "Jersey Knit", "Interlock", "Rib Knit", "Waffle Knit", "Ponte Knit", "French Terry", "Terry Cloth", "Sherpa", "Shearling (Faux)", "Down", "Viscose", "Rayon", "Modal", "Lyocell", "Tencel", "Recycled Polyester", "Nylon", "Polyamide", "Elastane/Spandex/Lycra", "Acrylic", "Acetate", "Neoprene", "Scuba Knit", "Gore-Tex", "Pertex", "Softshell", "Hardshell", "Leather (Full-Grain)", "Leather (Top-Grain)", "Nubuck", "Vegan Leather", "PU Leather", "PVC",

            // Fast Fashion Brands
            "H&M", "Zara", "Uniqlo", "Gap", "Old Navy", "Banana Republic", "Mango", "Marks & Spencer", "Massimo Dutti", "COS", "Monki", "Pull&Bear", "Bershka", "Stradivarius", "Topshop", "ASOS", "Boohoo", "Missguided", "PrettyLittleThing", "Urban Outfitters", "Free People", "Anthropologie", "Abercrombie & Fitch", "Hollister", "American Eagle", "Aritzia", "Express", "Forever 21", "Shein", "Fashion Nova",

            // Streetwear Brands
            "Supreme", "Stüssy", "Palace", "Off-White", "A Bathing Ape (BAPE)", "Kith", "Fear of God Essentials", "Anti Social Social Club", "Aimé Leon Dore", "Carhartt WIP", "Obey", "WTAPS", "The Hundreds", "Billionaire Boys Club", "PLEASURES", "Rhude", "Represent", "Palm Angels", "Golf Wang", "Heron Preston", "Noah", "Stone Island", "C.P. Company", "Y-3", "Aries", "1017 ALYX 9SM", "Daily Paper", "Patta", "Neighborhood (NBHD)",

            // Luxury Brands
            "Gucci", "Louis Vuitton", "Dior", "Chanel", "Prada", "Hermès", "Saint Laurent", "Balenciaga", "Givenchy", "Fendi", "Bottega Veneta", "Valentino", "Versace", "Burberry", "Loewe", "Celine", "Miu Miu", "Alexander McQueen", "Balmain", "Kenzo", "Moncler", "Zegna", "Brunello Cucinelli", "Ferragamo", "Etro", "Tom Ford", "Loro Piana", "Maison Margiela", "Lanvin", "Ralph Lauren Purple Label",

            // Sportswear Brands
            "Nike", "Adidas", "Puma", "Reebok", "Under Armour", "New Balance", "Asics", "Skechers", "Fila", "Champion", "Lululemon", "Gymshark", "Athleta", "Alo Yoga", "Outdoor Voices", "On", "Hoka", "Brooks", "Saucony", "Mizuno", "The North Face", "Patagonia", "Columbia", "Arc'teryx", "Salomon", "Merrell", "Mammut", "Helly Hansen", "Rab", "Mountain Hardwear",

            // Footwear Brands
            "Converse", "Vans", "Timberland", "Dr. Martens", "Clarks", "Birkenstock", "UGG", "Aldo", "Steve Madden", "Red Wing", "Wolverine", "Caterpillar", "Allen Edmonds", "Johnston & Murphy", "Loake", "Church's", "Cole Haan",

            // Bags & Luggage Brands
            "Coach", "Michael Kors", "Kate Spade", "Tory Burch", "Longchamp", "Rimowa", "Samsonite", "American Tourister", "Tumi", "Away", "Delsey", "Briggs & Riley", "Herschel", "Eastpak", "Fjällräven", "Kipling", "JanSport", "Bellroy", "Rains", "Cuyana", "Strathberry", "Polène", "Marc Jacobs", "JW Pei", "Filson", "Peak Design",

            // Jewelry & Watches Brands
            "Ray-Ban", "Oakley", "Persol", "Warby Parker", "Maui Jim", "Gentle Monster", "Fossil", "Daniel Wellington", "Casio", "G-Shock", "Seiko", "Citizen", "Tissot", "Swatch", "Tag Heuer", "Omega", "Rolex", "Bulgari", "Cartier", "Tiffany & Co.", "Pandora", "Swarovski", "Mejuri", "Missoma", "Monica Vinader", "Thomas Sabo", "APM Monaco", "Skagen", "MVMT",

            // Lingerie & Intimates Brands
            "Victoria's Secret", "Calvin Klein Underwear", "Aerie", "Savage X Fenty", "La Senza", "Intimissimi", "Triumph", "Chantelle", "ThirdLove", "Spanx", "Commando", "Skims", "Hanes", "Jockey", "Fruit of the Loom", "Marks & Spencer", "Etam", "Wacoal", "Oysho", "Hunkemöller", "Bonds", "Bonobos Underwear", "Tommy Hilfiger Underwear", "Bali", "Bare Necessities", "Zivame", "Amante", "Enamor", "Clovia",

            // Indian Brands
            "Fabindia", "Biba", "W", "Global Desi", "AND", "Manyavar", "Sojanya", "Sabyasachi", "Anita Dongre", "Ritu Kumar", "Manish Malhotra", "Raymond", "Peter England", "Allen Solly", "Van Heusen", "Louis Philippe", "Pantaloons", "Westside", "Max Fashion", "Reliance Trends", "Allen Cooper", "Being Human", "HRX", "Bewakoof", "Bata", "Woodland", "Red Chief", "Liberty", "Metro Shoes", "Mochi",

            // Kids Brands
            "Carter's", "OshKosh B'gosh", "GAP Kids", "H&M Kids", "Zara Kids", "Mothercare", "The Children's Place", "Justice", "Peppermint", "Allen Solly Junior", "U.S. Polo Assn. Kids", "Nike Kids", "Adidas Kids", "Puma Kids", "Crocs Kids", "Clarks Kids", "Skechers Kids", "Babyhug", "Hopscotch", "Chicco"
    ));
    private ArrayList<String> currentSuggestions = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        EditText searchQuery = findViewById(R.id.et_search_query);
        ImageView searchIcon = findViewById(R.id.search_icon);
        RecyclerView searchSuggestions = findViewById(R.id.rv_search_suggestions);

        searchSuggestions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchSuggestionAdapter(this, currentSuggestions);
        searchSuggestions.setAdapter(adapter);

        searchQuery.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                Intent shoppingIntent = new Intent(this, ShoppingActivity.class);
                shoppingIntent.putExtra("SEARCH_QUERY", v.getText().toString());
                startActivity(shoppingIntent);
                return true;
            }
            return false;
        });

        searchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSuggestions.clear();
                if (!s.toString().isEmpty()) {
                    for (String suggestion : allSuggestions) {
                        if (suggestion.toLowerCase().contains(s.toString().toLowerCase())) {
                            currentSuggestions.add(suggestion);
                        }
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Circular reveal animation
        View searchBar = findViewById(R.id.search_bar_container);
        searchBar.post(() -> {
            int cx = searchBar.getWidth() / 2;
            int cy = searchBar.getHeight() / 2;
            float finalRadius = (float) Math.hypot(cx, cy);
            Animator anim = ViewAnimationUtils.createCircularReveal(searchBar, cx, cy, 0f, finalRadius);
            searchBar.setVisibility(View.VISIBLE);
            anim.start();
        });
    }
}
