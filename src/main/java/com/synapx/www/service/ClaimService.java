package com.synapx.www.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.synapx.www.model.ClaimResult;

@Service
public class ClaimService 
{
	public ClaimResult process(Map<String, Object> fields) 
	{
        ClaimResult result = new ClaimResult();
        result.setExtractedFields(fields);
        
        List<String> missing = findMissingMandatoryFields(fields);
        result.setMissingFields(missing);

        String description = String.valueOf(
                fields.getOrDefault("description", "")
        ).toLowerCase();

        Double damageObj = (Double) fields.get("estimatedDamage");
        double damage = damageObj != null ? damageObj : 0.0;

        String claimType = String.valueOf(
                fields.getOrDefault("claimType", "")
        );

        
        if (!missing.isEmpty()) {
            result.setRecommendedRoute("Manual review");
            result.setReasoning("Missing mandatory fields: " + String.join(", ", missing));
        } 
        
        else if (description.contains("fraud") || description.contains("inconsistent") || description.contains("staged")) {
            result.setRecommendedRoute("Investigation Flag");
            result.setReasoning("Flagged due to suspicious keywords in description.");
        } 
        
        else if ("injury".equalsIgnoreCase(claimType)) {
            result.setRecommendedRoute("Specialist Queue");
            result.setReasoning("Claim involves bodily injury requiring specialist review.");
        } 
        // Rule: If estimated damage < $25,000 -> Fast-track [3]
        else if (damage < 25000) {
            result.setRecommendedRoute("Fast-track");
            result.setReasoning("Estimated damage is under $25,000 threshold.");
        } 
        else {
            result.setRecommendedRoute("Standard Workflow");
            result.setReasoning("Routine claim with all fields present.");
        }

        return result;
    }

    private List<String> findMissingMandatoryFields(Map<String, Object> fields) {
        List<String> mandatory = Arrays.asList("policyNumber", "claimType", "dateOfLoss", "estimatedDamage");
        List<String> missing = new ArrayList<>();
        for (String field : mandatory) {
            if (fields.get(field) == null || fields.get(field).toString().isEmpty()) {
                missing.add(field);
            }
        }
        return missing;
    }
}

