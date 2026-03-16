package com.bankaudit.superwise;

import com.bankaudit.superwise.dao.MaintHealthIndexDao;
import com.bankaudit.superwise.model.MaintHealthIndex;
import com.bankaudit.superwise.service.MaintHealthIndexServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintHealthIndexServiceTest {

    @Mock
    private MaintHealthIndexDao maintHealthIndexDao;

    @InjectMocks
    private MaintHealthIndexServiceImpl maintHealthIndexService;

    private MaintHealthIndex testIndex;

    @BeforeEach
    void setUp() {
        testIndex = new MaintHealthIndex();
        testIndex.setLegalEntityCode(1);
        testIndex.setHealthIndexCode("HI001");
        testIndex.setHealthIndexDesc("Good Health");
        testIndex.setMinValue(80.0);
        testIndex.setMaxValue(100.0);
        testIndex.setColorCode("#00FF00");
        testIndex.setEntityStatus("Active");
        testIndex.setStatus("A");
        testIndex.setMaker("admin");
    }

    @Test
    void testCreate() {
        doNothing().when(maintHealthIndexDao).save(any(MaintHealthIndex.class));

        assertDoesNotThrow(() -> maintHealthIndexService.create(testIndex));

        assertNotNull(testIndex.getMakerTimestamp());
        verify(maintHealthIndexDao).save(testIndex);
    }

    @Test
    void testUpdate() {
        doNothing().when(maintHealthIndexDao).update(any(MaintHealthIndex.class));

        testIndex.setHealthIndexDesc("Updated Description");
        assertDoesNotThrow(() -> maintHealthIndexService.update(testIndex));

        assertNotNull(testIndex.getMakerTimestamp());
        verify(maintHealthIndexDao).update(testIndex);
    }

    @Test
    void testGetAll() {
        MaintHealthIndex index2 = new MaintHealthIndex();
        index2.setLegalEntityCode(1);
        index2.setHealthIndexCode("HI002");
        index2.setHealthIndexDesc("Average Health");

        when(maintHealthIndexDao.getAll(1)).thenReturn(Arrays.asList(testIndex, index2));

        List<MaintHealthIndex> result = maintHealthIndexService.getAll(1);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("HI001", result.get(0).getHealthIndexCode());
    }

    @Test
    void testGetAll_Empty() {
        when(maintHealthIndexDao.getAll(999)).thenReturn(Collections.emptyList());

        List<MaintHealthIndex> result = maintHealthIndexService.getAll(999);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetByCode() {
        when(maintHealthIndexDao.getByCode(1, "HI001")).thenReturn(testIndex);

        MaintHealthIndex result = maintHealthIndexService.getByCode(1, "HI001");

        assertNotNull(result);
        assertEquals("HI001", result.getHealthIndexCode());
        assertEquals("Good Health", result.getHealthIndexDesc());
    }

    @Test
    void testGetByCode_NotFound() {
        when(maintHealthIndexDao.getByCode(1, "UNKNOWN")).thenReturn(null);

        MaintHealthIndex result = maintHealthIndexService.getByCode(1, "UNKNOWN");

        assertNull(result);
    }

    @Test
    void testDelete() {
        when(maintHealthIndexDao.getByCode(1, "HI001")).thenReturn(testIndex);
        doNothing().when(maintHealthIndexDao).delete(any(MaintHealthIndex.class));

        assertDoesNotThrow(() -> maintHealthIndexService.delete(1, "HI001", "admin"));

        verify(maintHealthIndexDao).delete(testIndex);
    }

    @Test
    void testDelete_NotFound() {
        when(maintHealthIndexDao.getByCode(1, "UNKNOWN")).thenReturn(null);

        assertDoesNotThrow(() -> maintHealthIndexService.delete(1, "UNKNOWN", "admin"));

        verify(maintHealthIndexDao, never()).delete(any(MaintHealthIndex.class));
    }
}
