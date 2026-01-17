module imageservice {
    // These allow your code to see the AWS SDK
    requires software.amazon.awssdk.services.rekognition;
    requires software.amazon.awssdk.auth;
    requires software.amazon.awssdk.core;
    requires software.amazon.awssdk.regions;

    // Required for BufferedImage and other desktop classes
    requires java.desktop;
    requires org.slf4j;

    // This allows the securityservice to use the interface
    exports com.udacity.catpoint.image.service;
}