package com.rapid.api;

import static com.rapid.framework.data.state.State.useState;

import org.junit.Test;

import static org.junit.Assert.*;

import com.rapid.framework.data.state.State;
import com.rapid.framework.data.state.ViewModels;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        TestViewModel viewModel = ViewModels.on(this).load(TestViewModel.class);
        viewModel.name.observe(this, s -> s.toLowerCase());
    }
}