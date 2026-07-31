package com.pgadvisor.rules;

import com.pgadvisor.model.CurrentPgConfig;
import com.pgadvisor.model.Recommendation;
import com.pgadvisor.model.ServerProfile;
import java.util.List;

public interface Advisor {
    List<Recommendation> advise(ServerProfile profile, CurrentPgConfig currentConfig);

    default String name() {
        return getClass().getSimpleName();
    }
}
