package com.example.greenfinance.data.repositoryImpl;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.test.core.app.ApplicationProvider;

import com.example.greenfinance.common.util.SecurePreferences;
import com.example.greenfinance.data.remote.api.UserService;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.repositoryImpl.AvatarRepository;
import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.io.File;
import java.io.FileOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class AvatarRepositoryTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private Context context;

    @Before
    public void setup() {
        context = ApplicationProvider.getApplicationContext();
        SecurePreferences.init(context);
        SecurePreferences.saveUserInfo(1L, "u");
    }

    @Test
    public void updateAvatar_savesLocalAndRemote() throws Exception {
        MockWebServer server = new MockWebServer();
        server.start();

        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"success\":true,\"code\":200,\"message\":\"success\",\"data\":{\"avatar_path\":\"uploads/a.jpg\"}}"));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"success\":true,\"code\":200,\"message\":\"success\",\"data\":{\"id\":1,\"avatarPath\":\"uploads/a.jpg\"}}"));

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(server.url("/api/"))
                .client(new OkHttpClient.Builder().build())
                .addConverterFactory(GsonConverterFactory.create(new Gson()))
                .build();

        UserService service = retrofit.create(UserService.class);
        AvatarRepository repository = new AvatarRepository(service, new com.example.greenfinance.common.avatar.AvatarManager());

        File src = File.createTempFile("avatar_src_", ".jpg", context.getCacheDir());
        try (FileOutputStream fos = new FileOutputStream(src)) {
            Bitmap bmp = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888);
            bmp.eraseColor(Color.BLUE);
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            bmp.recycle();
        }
        Uri uri = Uri.fromFile(src);

        BaseResponse<AvatarRepository.AvatarUpdateResult> resp = getOrAwaitValue(repository.updateAvatar(context, 1L, uri));
        assertNotNull(resp);
        assertTrue(resp.isSuccess());
        assertNotNull(resp.getData());

        String local = SecurePreferences.getAvatarLocalPath();
        assertNotNull(local);
        assertTrue(new File(local).exists());

        String remotePath = SecurePreferences.getAvatarRemotePath();
        assertNotNull(remotePath);
        assertTrue(remotePath.contains("uploads/a.jpg"));

        server.shutdown();
    }

    private static <T> T getOrAwaitValue(LiveData<T> liveData) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        final Object[] data = new Object[1];
        liveData.observeForever(t -> {
            data[0] = t;
            latch.countDown();
        });
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new AssertionError("LiveData value was never set.");
        }
        return (T) data[0];
    }
}
