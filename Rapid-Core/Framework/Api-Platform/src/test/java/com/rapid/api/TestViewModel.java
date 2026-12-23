package com.rapid.api;

import static com.rapid.framework.data.state.State.useState;

import com.rapid.framework.data.state.State;

public class TestViewModel {
    public State<String> name = useState("Jay");
}
