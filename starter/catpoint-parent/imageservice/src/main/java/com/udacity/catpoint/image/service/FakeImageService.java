package com.udacity.catpoint.image.service;

import java.awt.image.BufferedImage;

public class FakeImageService implements ImageService {

    private boolean catDetected = false;

    @Override
    public boolean imageContainsCat(BufferedImage image, float confidenceThreshold) {
        return catDetected;
    }

    public void setCatDetected(boolean catDetected) {
        this.catDetected = catDetected;
    }
}