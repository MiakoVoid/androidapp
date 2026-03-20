package com.example.greenfinance.common.avatar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;
import java.io.FileOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class AvatarManagerTest {

    @Test
    public void compressToAvatarFile_outputs256AndUnderLimit() throws Exception {
        Context context = ApplicationProvider.getApplicationContext();

        Bitmap bmp = Bitmap.createBitmap(1024, 768, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(Color.GREEN);

        File src = File.createTempFile("avatar_src_", ".png", context.getCacheDir());
        try (FileOutputStream fos = new FileOutputStream(src)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        bmp.recycle();

        Uri uri = Uri.fromFile(src);
        AvatarManager manager = new AvatarManager();
        File out = manager.compressToAvatarFile(context, uri, 1L);

        assertTrue(out.exists());
        assertTrue(out.length() > 0);
        assertTrue(out.length() <= AvatarManager.MAX_BYTES);

        Bitmap outBmp = BitmapFactory.decodeFile(out.getAbsolutePath());
        assertNotNull(outBmp);
        assertEquals(AvatarManager.TARGET_SIZE, outBmp.getWidth());
        assertEquals(AvatarManager.TARGET_SIZE, outBmp.getHeight());
        outBmp.recycle();
    }
}

