package com.rapid.android.ui.widget.partial;

import android.content.Intent;

import androidx.annotation.Nullable;

import com.rapid.api.component.widget.partial.PartialContainer;
import com.rapid.api.component.widget.partial.PartialPage;

import java.util.ArrayList;
import java.util.List;

public class PartialManager implements com.rapid.api.component.widget.partial.PartialManager {
    private List<PartialContainer> containers;

    @Override
    public void createPartialPage(PartialContainer container, PartialPage page) {
        page.buildOn(container);
        if (containers == null) {
            containers = new ArrayList<>();
        }
        containers.add(container);
    }

    @Override
    public void onPause() {
        if (containers != null) {
            for (PartialContainer container : containers) {
                container.onPause();
            }
        }
    }

    @Override
    public void onStop() {
        if (containers != null) {
            for (PartialContainer container : containers) {
                container.onStop();
            }
        }
    }

    @Override
    public void onResume() {
        if (containers != null) {
            for (PartialContainer container : containers) {
                container.onResume();
            }
        }
    }

    @Override
    public void onDestroy() {
        if (containers != null) {
            for (PartialContainer container : containers) {
                container.onDestroy();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (containers != null) {
            for (PartialContainer container : containers) {
                container.onActivityResult(requestCode, resultCode, data);
            }
        }
    }
}
