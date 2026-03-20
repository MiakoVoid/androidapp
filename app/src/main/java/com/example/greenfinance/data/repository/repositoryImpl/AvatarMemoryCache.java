package com.example.greenfinance.data.repository.repositoryImpl;

public final class AvatarMemoryCache {
    private static volatile AvatarState state = new AvatarState(null, null, null);

    private AvatarMemoryCache() {
    }

    public static AvatarState get() {
        return state;
    }

    public static void update(String localAbsolutePath, String remoteUrl, String remotePath) {
        state = new AvatarState(localAbsolutePath, remoteUrl, remotePath);
    }

    public static final class AvatarState {
        public final String localAbsolutePath;
        public final String remoteUrl;
        public final String remotePath;

        public AvatarState(String localAbsolutePath, String remoteUrl, String remotePath) {
            this.localAbsolutePath = localAbsolutePath;
            this.remoteUrl = remoteUrl;
            this.remotePath = remotePath;
        }
    }
}

