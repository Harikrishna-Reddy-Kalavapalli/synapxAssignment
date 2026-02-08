package com.synapx.www.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ExtractionService 
{
	public Map<String, Object> fieldsExtract(MultipartFile file) throws IOException 
	{

    Map<String, Object> extractedFields = new HashMap<>();
    
    try (PDDocument document = PDDocument.load(file.getInputStream())) {
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);

       
        extractedFields.put("policyNumber", findValue(text, "POLICY NUMBER\\s*(.*)"));

        
        extractedFields.put("policyholderName", findValue(text, "NAME OF INSURED\\s*(.*)"));

        
        extractedFields.put("dateOfLoss", findValue(text, "DATE OF LOSS AND TIME\\s*(\\d{2}/\\d{2}/\\d{4})"));

        
        extractedFields.put("description", findValue(text, "DESCRIPTION OF ACCIDENT\\s*([\\s\\S]*?)(?=LOSS)"));
        String estimateStr = findValue(text, "ESTIMATE AMOUNT\\s*\\$?\\s*([\\d,.]+)");
        if (estimateStr != null) 
        {
            extractedFields.put("estimatedDamage", Double.parseDouble(estimateStr.replace(",", "")));
        }

       
        if (text.toLowerCase().contains("injury") || text.toLowerCase().contains("injured")) {
            extractedFields.put("claimType", "injury");
        } else {
            extractedFields.put("claimType", "property");
        }
    }
    return extractedFields;
}

    private String findValue(String text, String regex) 
    {
    Pattern pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    Matcher matcher = pattern.matcher(text);
    if (matcher.find() && matcher.groupCount() >= 1) 
    {
        return matcher.group(1).trim();
    }
    return null;
}
}

