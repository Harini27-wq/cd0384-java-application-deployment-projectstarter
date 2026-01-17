module securityservice {
    // Require the imageservice module
    requires imageservice;

    // Java standard modules
    requires java.desktop;
    requires java.prefs;

    // Third-party dependencies
    requires com.google.gson;
    requires com.google.guice;
    requires com.google.common;
    requires com.miglayout.swing;

    // Logging
    requires org.slf4j;

    // Export packages
    exports com.udacity.catpoint.security.service;
    exports com.udacity.catpoint.security.data;
    exports com.udacity.catpoint.security.application;

    // Open packages for reflection (Guice, Gson)
    opens com.udacity.catpoint.security.service to com.google.guice;
    opens com.udacity.catpoint.security.data to com.google.gson;
    opens com.udacity.catpoint.security.application to com.google.guice;
}