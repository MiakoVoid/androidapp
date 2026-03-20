package com.example.greenfinance.data.repositoryImpl;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.greenfinance.data.repository.repositoryImpl.AvatarRepository;

public class AvatarRepositoryUtilsTest {

    @Test
    public void parseAvatarPath_supportsMultipleKeys() {
        Map<String, Object> data = new HashMap<>();
        data.put("avatar_path", "uploads/a.jpg");
        assertEquals("uploads/a.jpg", AvatarRepository.parseAvatarPath(data));

        data.clear();
        data.put("avatarPath", "uploads/b.jpg");
        assertEquals("uploads/b.jpg", AvatarRepository.parseAvatarPath(data));

        data.clear();
        data.put("filePath", "uploads/c.jpg");
        assertEquals("uploads/c.jpg", AvatarRepository.parseAvatarPath(data));
    }

    @Test
    public void parseAvatarPath_supportsString() {
        assertEquals("uploads/a.jpg", AvatarRepository.parseAvatarPath("uploads/a.jpg"));
    }

    @Test
    public void buildAvatarUrl_handlesAbsoluteUrl() {
        assertEquals("https://x.y/a.jpg", AvatarRepository.buildAvatarUrl("https://x.y/a.jpg"));
    }

    @Test
    public void buildAvatarUrl_handlesRelativePath() {
        String url = AvatarRepository.buildAvatarUrl("uploads/a.jpg");
        assertEquals("http://localhost:8080/uploads/a.jpg", url);
    }

    @Test
    public void buildAvatarUrl_handlesNull() {
        assertNull(AvatarRepository.buildAvatarUrl(null));
    }
}

