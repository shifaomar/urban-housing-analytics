package com.example.cis4900.spring.template.trends.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

public class LabourMarketModelTest {

    @Test
    public void testGettersAndSetters() {
        LabourMarketModel model = new LabourMarketModel();
        model.setRecNum(1);
        model.setSurveyYear(2024);
        model.setSurveyMonth(2);
        model.setLabourForceStatus(3);
        model.setProvinceCode(20);
        model.setCma(5);
        model.setAge12(10);
        model.setAge6(5);
        model.setSex(1);
        model.setMaritalStatus(2);
        model.setEducation(3);
        model.setMultipleJobHolder(1);
        model.setEverWorked(1);
        model.setFullTimePartTime(2);
        model.setClassOfWorker(4);
        model.setImmigrantStatus(2);
        model.setNaics21(15);
        model.setNoc10(8);
        model.setHourlyEarnings(new BigDecimal("15.50"));
        model.setUnionStatus(1);
        model.setJobPermanency(3);
        model.setFirmSize(2);
        model.setDurationUnemployment(10);
        model.setFlowsIntoUnemployment(2);
        model.setStudentStatus(1);
        model.setEconomicFamilyType(4);
        model.setFinalWeight(new BigDecimal("1.234"));

        assertEquals(1, model.getRecNum());
        assertEquals(2024, model.getSurveyYear());
        assertEquals(2, model.getSurveyMonth());
        assertEquals(3, model.getLabourForceStatus());
        assertEquals(20, model.getProvinceCode());
        assertEquals(5, model.getCma());
        assertEquals(10, model.getAge12());
        assertEquals(5, model.getAge6());
        assertEquals(1, model.getSex());
        assertEquals(2, model.getMaritalStatus());
        assertEquals(3, model.getEducation());
        assertEquals(1, model.getMultipleJobHolder());
        assertEquals(1, model.getEverWorked());
        assertEquals(2, model.getFullTimePartTime());
        assertEquals(4, model.getClassOfWorker());
        assertEquals(2, model.getImmigrantStatus());
        assertEquals(15, model.getNaics21());
        assertEquals(8, model.getNoc10());
        assertEquals(new BigDecimal("15.50"), model.getHourlyEarnings());
        assertEquals(1, model.getUnionStatus());
        assertEquals(3, model.getJobPermanency());
        assertEquals(2, model.getFirmSize());
        assertEquals(10, model.getDurationUnemployment());
        assertEquals(2, model.getFlowsIntoUnemployment());
        assertEquals(1, model.getStudentStatus());
        assertEquals(4, model.getEconomicFamilyType());
        assertEquals(new BigDecimal("1.234"), model.getFinalWeight());
    }

    @Test
    public void testToString() {
        LabourMarketModel model = new LabourMarketModel();
        model.setRecNum(1);
        model.setSurveyYear(2024);
        model.setSurveyMonth(2);
        model.setLabourForceStatus(3);
        model.setProvinceCode(20);
        model.setCma(5);
        model.setAge12(10);
        model.setAge6(5);
        model.setSex(1);
        model.setMaritalStatus(2);
        model.setEducation(3);
        model.setMultipleJobHolder(1);
        model.setEverWorked(1);
        model.setFullTimePartTime(2);
        model.setClassOfWorker(4);
        model.setImmigrantStatus(2);
        model.setNaics21(15);
        model.setNoc10(8);
        model.setHourlyEarnings(new BigDecimal("15.50"));
        model.setUnionStatus(1);
        model.setJobPermanency(3);
        model.setFirmSize(2);
        model.setDurationUnemployment(10);
        model.setFlowsIntoUnemployment(2);
        model.setStudentStatus(1);
        model.setEconomicFamilyType(4);
        model.setFinalWeight(new BigDecimal("1.234"));

        String str = model.toString();
        // Verify that the output contains key fields.
        assertTrue(str.contains("recNum=1"));
        assertTrue(str.contains("surveyYear=2024"));
        assertTrue(str.contains("hourlyEarnings=15.50"));
    }
}
