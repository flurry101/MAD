package com.example.campuschowk;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SplashFragment extends Fragment {
    public interface Listener {
        void onEnterCampus();
    }

    public SplashFragment() {
        super(R.layout.fragment_splash);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        View phone = view.findViewById(R.id.phoneFrame);
        View card = view.findViewById(R.id.splashCard);
        Button enter = view.findViewById(R.id.enterCampus);

        phone.setAlpha(0f);
        phone.setScaleX(0.92f);
        phone.setScaleY(0.92f);
        phone.postDelayed(() -> phone.animate()
                .alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(620)
                .setInterpolator(new OvershootInterpolator(0.65f))
                .start(), 100);
        card.setAlpha(0f);
        card.setTranslationY(18f);
        card.animate().alpha(1f).translationY(0f)
                .setDuration(480)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        enter.setOnClickListener(button -> {
            button.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90)
                    .withEndAction(() -> button.animate().scaleX(1f).scaleY(1f).setDuration(130).start())
                    .start();
            if (getActivity() instanceof Listener) {
                button.postDelayed(() -> ((Listener) getActivity()).onEnterCampus(), 130);
            }
        });
    }
}