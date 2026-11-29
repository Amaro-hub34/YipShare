package com.startupidea.yipshare.control;

import com.startupidea.yipshare.R;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import com.startupidea.yipshare.util.ConfirmDialogUtil;
import com.startupidea.yipshare.util.TaskUtil;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.startupidea.yipshare.adapters.NeighborAdapter;
import com.startupidea.yipshare.database.repository.CondominiumDAO;
import com.startupidea.yipshare.service.condominium.CondominiumService;
import com.startupidea.yipshare.dto.condominium.Neighbor;
import com.startupidea.yipshare.database.repository.SessionRepository;
import com.startupidea.yipshare.dto.user.User;

public class NeighborsActivity extends AppCompatActivity {

    private CondominiumService condominiumService;
    private String userId;
    private String condominiumId;
    private RecyclerView neighborList;
    private NeighborAdapter neighborAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_neighbors);

        Guideline guidelineHeader = findViewById(R.id.guideline_header);
        Guideline guidelineStatus = findViewById(R.id.guideline_status);
        int headerBase = (int) (48 * getResources().getDisplayMetrics().density);
        neighborList = findViewById(R.id.rv_vecinos);
        int listPadding = neighborList.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            guidelineStatus.setGuidelineBegin(bars.top);
            guidelineHeader.setGuidelineBegin(headerBase + bars.top);
            neighborList.setPadding(neighborList.getPaddingLeft(), neighborList.getPaddingTop(),
                    neighborList.getPaddingRight(), listPadding + bars.bottom);

            return insets;
        });
        findViewById(R.id.btn_regresar).setOnClickListener(v -> finish());

        condominiumService = new CondominiumService(new CondominiumDAO(this));
        SessionRepository session = new SessionRepository(this);
        userId = session.getUserId();
        condominiumId = session.getCondominiumId();
        neighborAdapter = new NeighborAdapter(new NeighborAdapter.OnNeighborAction() {
            @Override
            public void onNeighborClick(Neighbor neighbor) {
                startActivity(UserFeedbackActivity.intentFor(NeighborsActivity.this, new User(neighbor.getUserId(), neighbor.getUsername())));
            }

            @Override
            public void onLoanAccessChange(Neighbor neighbor, boolean allowed) {
                confirmLoanAccess(neighbor, allowed);
            }
        });
        neighborList.setAdapter(neighborAdapter);
        showNeighbors();
    }

    private void showNeighbors() {
        TaskUtil.run(this, () -> condominiumService.getAllNeighbors(userId, condominiumId), neighborAdapter::submitList, e -> {
            Toast.makeText(this, e.getMessageRes(), Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void confirmLoanAccess(Neighbor neighbor, boolean allowed) {
        ConfirmDialogUtil.show(this,
                getString(allowed ? R.string.confirmar_dar_acceso : R.string.confirmar_quitar_acceso,
                        neighbor.getUsername()),
                () -> TaskUtil.run(this,
                        () -> condominiumService.modifyLoanAccess(userId, neighbor.getUserId(), condominiumId, allowed),
                        this::showNeighbors,
                        e -> {
                            Toast.makeText(this, e.getMessageRes(), Toast.LENGTH_SHORT).show();
                            restoreSwitch(neighbor);
                        }),
                () -> restoreSwitch(neighbor));
    }

    private void restoreSwitch(Neighbor neighbor) {
        int position = neighborAdapter.getCurrentList().indexOf(neighbor);
        if (position >= 0) neighborAdapter.notifyItemChanged(position);
    }
}
