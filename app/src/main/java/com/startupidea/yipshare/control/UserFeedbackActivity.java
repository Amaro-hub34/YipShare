package com.startupidea.yipshare.control;

import com.startupidea.yipshare.R;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.startupidea.yipshare.database.repository.UserDAO;
import com.startupidea.yipshare.dto.user.User;
import com.startupidea.yipshare.service.user.UserService;
import com.startupidea.yipshare.util.FeedbackSectionUtil;
import com.startupidea.yipshare.util.TaskUtil;

import java.util.Locale;

public class UserFeedbackActivity extends AppCompatActivity {

    public static Intent intentFor(Context context, User user) {
        Intent intent = new Intent(context, UserFeedbackActivity.class);
        user.putInto(intent);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_feedback);

        Guideline guidelineHeader = findViewById(R.id.guideline_header);
        Guideline guidelineStatus = findViewById(R.id.guideline_status);
        int headerBase = (int) (48 * getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            guidelineStatus.setGuidelineBegin(bars.top);
            guidelineHeader.setGuidelineBegin(headerBase + bars.top);
            findViewById(R.id.scroll_feedback).setPadding(0, 0, 0, bars.bottom);

            return insets;
        });
        findViewById(R.id.btn_regresar).setOnClickListener(v -> finish());

        String userId = User.fromIntent(getIntent()).getId();
        UserService userService = new UserService(new UserDAO(this));
        TaskUtil.run(this, () -> userService.getUserProfile(userId), profile -> {
            ((TextView) findViewById(R.id.tv_titulo_pantalla)).setText(profile.getUsername());
            ((RatingBar) findViewById(R.id.rb_calificacion)).setRating(profile.getRating());
            ((TextView) findViewById(R.id.tv_calificacion_numero))
                    .setText(String.format(Locale.getDefault(), "%.1f", profile.getRating()));
            FeedbackSectionUtil.attach(this, userId);
        }, e -> {
            Toast.makeText(this, e.getMessageRes(), Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
