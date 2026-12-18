package com.omega.automation.utils;

/** Catalogue of site URLs discovered from the live navigation. {name, path}. */
public final class SitePages {

    private SitePages() {
    }

    public static final String[][] PUBLIC = {
            {"Home", "/"},
            {"Login", "/login"},
            {"Contact", "/contact"},
            {"Products", "/products1"},
            {"Supplies", "/products/supplies"},
            {"Machines", "/machines"},
            {"Wholesale Pricing", "/wholesale_pricing"},
            {"Specials", "/resources/specials"},
            {"New Collections", "/products/mouldings-landing"},
            {"Did You Know", "/didYouKnow/all"},
            {"Marketing Materials", "/MarketingMaterials"},
            {"Instructional Videos", "/instructionalvideos"},
            {"Forms", "/forms"},
            {"Safety Data Sheets", "/MSDS"},
            {"Press Room", "/pressroom"},
            {"Frame Calculator", "/faq?type=calculator"},
            {"FAQ", "/faq"},
            {"Company", "/company"},
            {"Catalogs", "/resources/catalogs"},
            {"Moulding Catalog Index", "/mouldingcatindex"},
            {"RPS Moulding", "/rps"},
            {"Privacy Policy", "/privacy-policy"},
            {"Terms & Conditions", "/terms-conditions"},
            {"New Account Application", "/account/application"},
    };

    /** Category landing/listing pages that should list products. */
    public static final String[][] CATEGORIES = {
            {"Moulding", "/search?condition=productType%3DMoulding&landing=true"},
            {"Gallery Frames", "/search?q=&condition=productType%3DGallery%20Frames&landing=true"},
            {"Matboard", "/search?q=&condition=productType%3DMatboard&landing=true"},
            {"Glazing", "/search?q=&condition=productType%3DGlazing&landing=true"},
            {"Foamboard", "/search?q=&condition=productType%3DFoamboard&landing=true"},
    };

    /** Customer-only pages (require sign-in). */
    public static final String[][] ACCOUNT = {
            {"My Account Info", "/account"},
            {"Purchase History", "/account/purchase-history"},
            {"Account Balance", "/account/accountBalance?action=balance"},
            {"Order History", "/account/orders"},
            {"Manage Profile", "/account/manage"},
            {"My Pricing", "/account?popover=pricing_my"},
            {"Customer Service", "/account?popover=service_request"},
            {"Crossover Tool", "/account/crossover"},
            {"Favorites", "/resources/favorites"},
            {"Wishlist", "/wishlist/your"},
            {"Price Lists", "/resources/price-lists"},
            {"Shopping Cart", "/orders/shopping_cart"},
    };

    /** Pages that must NOT be viewable anonymously. */
    public static final String[][] PROTECTED = {
            {"My Account Info", "/account"},
            {"Purchase History", "/account/purchase-history"},
            {"Account Balance", "/account/accountBalance?action=balance"},
            {"Order History", "/account/orders"},
            {"Manage Profile", "/account/manage"},
    };
}
