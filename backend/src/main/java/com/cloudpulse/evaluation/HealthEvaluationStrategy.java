package com.cloudpulse.evaluation;

import com.cloudpulse.model.EvaluationPolicy;
import com.cloudpulse.model.ServiceStatus;

public interface HealthEvaluationStrategy {

    EvaluationPolicy policy();

    ServiceStatus evaluate(HealthCheckSnapshot snapshot);
}
