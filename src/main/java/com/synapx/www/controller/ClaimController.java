package com.synapx.www.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.synapx.www.model.ClaimResult;
import com.synapx.www.service.ClaimService;
import com.synapx.www.service.ExtractionService;

@RestController
@RequestMapping("/claim")
public class ClaimController 
{
	@Autowired
    private ExtractionService extractionService;

    @Autowired
    private ClaimService claimService;

    @PostMapping("/process")
    public ClaimResult processClaim(@RequestParam("file") MultipartFile file) 
    {
        try {
        	
        	 Map<String, Object> extractedFields = extractionService.fieldsExtract(file); 
             return claimService.process(extractedFields);
        	
          }
        catch(Exception e)
        {
        	throw new RuntimeException("Failed to process document: " + e.getMessage());
        }
        
    }

   
    
}

