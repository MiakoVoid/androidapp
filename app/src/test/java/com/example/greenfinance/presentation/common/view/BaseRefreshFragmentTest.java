package com.example.greenfinance.presentation.common.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.testing.FragmentScenario;
import androidx.lifecycle.Lifecycle;
import androidx.viewbinding.ViewBinding;

import com.example.greenfinance.common.event.RefreshManager;

import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class BaseRefreshFragmentTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    public static class TestRefreshFragment extends BaseRefreshFragment<ViewBinding> {
        public Runnable refreshAction = mock(Runnable.class);

        @Override
        protected ViewBinding inflateBinding(LayoutInflater inflater, ViewGroup container) {
            ViewBinding mockBinding = mock(ViewBinding.class);
            Mockito.when(mockBinding.getRoot()).thenReturn(mock(View.class));
            return mockBinding;
        }

        @Override
        protected void initViews() {}

        @Override
        protected void onRefresh() {
            refreshAction.run();
        }

        @Override
        protected String[] getRefreshScopes() {
            return new String[]{RefreshManager.SCOPE_GLOBAL};
        }
    }

    @Test
    public void testRefreshTriggeredWhenStarted() {
        FragmentScenario<TestRefreshFragment> scenario = FragmentScenario.launchInContainer(TestRefreshFragment.class);
        scenario.onFragment(fragment -> {
            RefreshManager.getInstance().notifyRefresh(RefreshManager.SCOPE_GLOBAL);
            verify(fragment.refreshAction, times(1)).run();
        });
    }

    @Test
    public void testRefreshNotTriggeredWhenCreated() {
        FragmentScenario<TestRefreshFragment> scenario = FragmentScenario.launchInContainer(TestRefreshFragment.class, null, Lifecycle.State.CREATED);
        scenario.onFragment(fragment -> {
            RefreshManager.getInstance().notifyRefresh(RefreshManager.SCOPE_GLOBAL);
            verify(fragment.refreshAction, never()).run();
        });
    }
}
