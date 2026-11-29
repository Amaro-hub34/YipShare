package com.startupidea.yipshare.control;

import com.startupidea.yipshare.R;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.startupidea.yipshare.util.TaskUtil;
import com.startupidea.yipshare.adapters.PrestamoAdapter;
import com.startupidea.yipshare.service.loan.LoanService;
import com.startupidea.yipshare.database.repository.LoanDAO;
import com.startupidea.yipshare.database.repository.SessionRepository;

import android.widget.Toast;

public class PrestamoActivity extends AppCompatActivity {

    private LoanService loanService;
    private final PrestamoAdapter loanAdapter = new PrestamoAdapter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_prestamo);

        Guideline guidelineHeader = findViewById(R.id.guideline_header);
        Guideline guidelineStatus = findViewById(R.id.guideline_status);
        View bottomNav = findViewById(R.id.bottom_nav);
        int headerBase = (int) (48 * getResources().getDisplayMetrics().density);
        int navBase = (int) (64 * getResources().getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            guidelineStatus.setGuidelineBegin(bars.top);
            guidelineHeader.setGuidelineBegin(headerBase + bars.top);

            bottomNav.setPadding(0, 0, 0, bars.bottom);
            ViewGroup.LayoutParams lp = bottomNav.getLayoutParams();
            lp.height = navBase + bars.bottom;
            bottomNav.setLayoutParams(lp);

            return insets;
        });

        loanService = new LoanService(new LoanDAO(this));
        ((RecyclerView) findViewById(R.id.rv_prestamos)).setAdapter(loanAdapter);

        findViewById(R.id.nav_inicio).setOnClickListener(v ->
                startActivity(new Intent(PrestamoActivity.this, PantallaPrincipalActivity.class)));

        findViewById(R.id.nav_reportes).setOnClickListener(v ->
                startActivity(new Intent(PrestamoActivity.this, ReporteActivity.class)));

        findViewById(R.id.nav_perfil).setOnClickListener(v ->
                startActivity(new Intent(PrestamoActivity.this, PerfilActivity.class)));
        findViewById(R.id.nav_agregar).setOnClickListener(v -> {
            startActivity(new Intent(PrestamoActivity.this, FormularioArticuloActivity.class));
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        SessionRepository session = new SessionRepository(this);
        TaskUtil.run(this, () -> loanService.getAllLoansByUserId(session.getUserId(), session.getCondominiumId()),
                loanAdapter::submitList,
                e -> Toast.makeText(this, e.getMessageRes(), Toast.LENGTH_SHORT).show());
    }
}
