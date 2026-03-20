package com.example.greenfinance.common.event;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.Observer;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class RefreshManagerTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private RefreshManager refreshManager;

    @Before
    public void setUp() {
        refreshManager = RefreshManager.getInstance();
    }

    @Test
    public void testNotifyRefresh() {
        Observer<RefreshManager.RefreshSignal> observer = mock(Observer.class);
        refreshManager.getSignal(RefreshManager.SCOPE_GLOBAL).observeForever(observer);

        refreshManager.notifyRefresh(RefreshManager.SCOPE_GLOBAL);

        ArgumentCaptor<RefreshManager.RefreshSignal> captor = ArgumentCaptor.forClass(RefreshManager.RefreshSignal.class);
        verify(observer).onChanged(captor.capture());

        RefreshManager.RefreshSignal signal = captor.getValue();
        assertNotNull(signal);
        assertEquals(RefreshManager.SCOPE_GLOBAL, signal.getScope());
    }

    @Test
    public void testNotifyRefreshWithParams() {
        Observer<RefreshManager.RefreshSignal> observer = mock(Observer.class);
        refreshManager.getSignal(RefreshManager.SCOPE_BILL).observeForever(observer);

        Map<String, Object> params = new HashMap<>();
        params.put("id", 123L);
        refreshManager.notifyRefresh(RefreshManager.SCOPE_BILL, params);

        ArgumentCaptor<RefreshManager.RefreshSignal> captor = ArgumentCaptor.forClass(RefreshManager.RefreshSignal.class);
        verify(observer).onChanged(captor.capture());

        RefreshManager.RefreshSignal signal = captor.getValue();
        assertNotNull(signal);
        assertEquals(RefreshManager.SCOPE_BILL, signal.getScope());
        assertEquals(123L, signal.getParams().get("id"));
    }
}
