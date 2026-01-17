package com.udacity.catpoint.security;

import com.udacity.catpoint.image.service.ImageService;
import com.udacity.catpoint.security.data.*;
import com.udacity.catpoint.security.service.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityService Tests")
class SecurityServiceTest {

    @Mock
    private SecurityRepository securityRepository;

    @Mock
    private ImageService imageService;

    @Mock
    private BufferedImage bufferedImage;

    private SecurityService securityService;
    private Sensor sensor;

    @BeforeEach
    void setUp() {
        securityService = new SecurityService(securityRepository, imageService);
        sensor = new Sensor("Test Sensor", SensorType.DOOR);
    }

    // Requirement 1
    @Test
    @DisplayName("Req1: Armed + sensor activated -> PENDING_ALARM")
    void armedSensorActivated_setPendingAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }

    // Requirement 2
    @Test
    @DisplayName("Req2: Armed + PENDING_ALARM + sensor activated -> ALARM")
    void armedPendingAlarmSensorActivated_setAlarm() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // Requirement 3
    @Test
    @DisplayName("Req3: PENDING_ALARM + all sensors inactive -> NO_ALARM")
    void pendingAlarmAllSensorsInactive_setNoAlarm() {
        sensor.setActive(true);
        Set<Sensor> sensors = new HashSet<>();
        sensors.add(sensor);

        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(securityRepository.getSensors()).thenReturn(sensors);

        securityService.changeSensorActivationStatus(sensor, false);

        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // Requirement 4
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Req4: ALARM active -> sensor changes don't affect alarm")
    void alarmActive_sensorChanges_noEffect(boolean active) {
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);

        securityService.changeSensorActivationStatus(sensor, active);

        verify(securityRepository, never()).setAlarmStatus(AlarmStatus.NO_ALARM);
        verify(securityRepository, never()).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }

    // Requirement 5
    @Test
    @DisplayName("Req5: Sensor already active + PENDING -> ALARM")
    void sensorAlreadyActivePending_setAlarm() {
        sensor.setActive(true);

        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // Requirement 6
    @Test
    @DisplayName("Req6: Sensor already inactive + deactivate -> no change")
    void sensorAlreadyInactiveDeactivated_noChange() {
        sensor.setActive(false);

        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);

        securityService.changeSensorActivationStatus(sensor, false);

        verify(securityRepository, never()).setAlarmStatus(any(AlarmStatus.class));
    }

    // Requirement 7
    @Test
    @DisplayName("Req7: Cat detected + ARMED_HOME -> ALARM")
    void catDetectedArmedHome_setAlarm() {
        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);

        securityService.processImage(bufferedImage);

        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    // Requirement 8
    @Test
    @DisplayName("Req8: No cat + sensors inactive -> NO_ALARM")
    void noCatSensorsInactive_setNoAlarm() {
        Set<Sensor> sensors = new HashSet<>();
        sensors.add(sensor);
        sensor.setActive(false);

        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(false);
        when(securityRepository.getSensors()).thenReturn(sensors);

        securityService.processImage(bufferedImage);

        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // Requirement 8 - Edge case
    @Test
    @DisplayName("Req8: No cat + sensors ACTIVE -> no alarm change")
    void noCatSensorsActive_noAlarmChange() {
        Set<Sensor> sensors = new HashSet<>();
        sensor.setActive(true);
        sensors.add(sensor);

        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(false);
        when(securityRepository.getSensors()).thenReturn(sensors);

        securityService.processImage(bufferedImage);

        verify(securityRepository, never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // Requirement 9
    @Test
    @DisplayName("Req9: System DISARMED -> NO_ALARM")
    void systemDisarmed_setNoAlarm() {
        securityService.setArmingStatus(ArmingStatus.DISARMED);

        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

    // Requirement 10
    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class, names = {"ARMED_HOME", "ARMED_AWAY"})
    @DisplayName("Req10: System armed -> all sensors reset to inactive")
    void systemArmed_resetAllSensorsInactive(ArmingStatus armingStatus) {
        Set<Sensor> sensors = new HashSet<>();
        Sensor sensor1 = new Sensor("Sensor1", SensorType.DOOR);
        Sensor sensor2 = new Sensor("Sensor2", SensorType.WINDOW);
        sensor1.setActive(true);
        sensor2.setActive(true);
        sensors.add(sensor1);
        sensors.add(sensor2);

        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        when(securityRepository.getSensors()).thenReturn(sensors);

        securityService.setArmingStatus(armingStatus);

        verify(securityRepository, times(2)).updateSensor(any(Sensor.class));
    }

    // Requirement 11
    @Test
    @DisplayName("Req11: ARMED_HOME while cat present -> ALARM")
    void armedHomeWithCatPresent_setAlarm() {
        when(imageService.imageContainsCat(any(), anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);

        securityService.processImage(bufferedImage);
        securityService.setArmingStatus(ArmingStatus.ARMED_HOME);

        verify(securityRepository, atLeastOnce()).setAlarmStatus(AlarmStatus.ALARM);
    }

    // Additional test
    @Test
    @DisplayName("Extra: DISARMED + sensor activated -> no alarm change")
    void disarmedSensorActivated_noAlarmChange() {
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);

        securityService.changeSensorActivationStatus(sensor, true);

        verify(securityRepository, never()).setAlarmStatus(any(AlarmStatus.class));
    }

    // Additional test
    @Test
    @DisplayName("Extra: PENDING + deactivate sensor but others active -> stays PENDING")
    void pendingOneSensorStillActive_staysPending() {
        Sensor sensor1 = new Sensor("Sensor1", SensorType.DOOR);
        Sensor sensor2 = new Sensor("Sensor2", SensorType.WINDOW);
        sensor1.setActive(true);
        sensor2.setActive(true);

        Set<Sensor> sensors = new HashSet<>();
        sensors.add(sensor1);
        sensors.add(sensor2);

        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(securityRepository.getSensors()).thenReturn(sensors);

        securityService.changeSensorActivationStatus(sensor1, false);

        verify(securityRepository, never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
}