package com.example.ecomovilbackend.vehicle.controller;

import com.example.ecomovilbackend.vehicle.service.VehicleDeletionAuthorization;
import com.example.ecomovilbackend.vehicle.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VehicleDeletionPermissionTest {
    @Test
    void forbiddenStatusDoesNotDeleteTheVehicle() throws Exception {
        VehicleService vehicles = mock(VehicleService.class);
        VehicleDeletionAuthorization authorization = mock(VehicleDeletionAuthorization.class);
        when(authorization.check("Bearer customer-token")).thenReturn(HttpStatus.FORBIDDEN);
        when(authorization.check(null)).thenReturn(HttpStatus.UNAUTHORIZED);
        var mvc = MockMvcBuilders.standaloneSetup(new VehicleController(vehicles, authorization)).build();

        mvc.perform(delete("/api/vehicles/1").header("Authorization", "Bearer customer-token"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/vehicles/1")).andExpect(status().isUnauthorized());
        verifyNoInteractions(vehicles);

        when(authorization.check("Bearer admin-token")).thenReturn(HttpStatus.NO_CONTENT);
        when(vehicles.delete(1L)).thenReturn(true);
        mvc.perform(delete("/api/vehicles/1").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isNoContent());
    }
}
