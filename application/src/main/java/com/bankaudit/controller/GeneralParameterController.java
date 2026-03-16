package com.bankaudit.controller;

import com.bankaudit.dto.ServiceStatus;
import com.bankaudit.model.GeneralParameter;
import com.bankaudit.repository.GeneralParameterRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Optional;

@RestController
@RequestMapping("/api/generalParameter")
public class GeneralParameterController {

    private static final Logger logger = LoggerFactory.getLogger(GeneralParameterController.class);

    @Autowired
    private GeneralParameterRepository generalParameterRepository;

    @PostMapping
    public ServiceStatus create(@RequestBody GeneralParameter generalParameter) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            generalParameter.setMakerTimestamp(new Date());
            generalParameter.setStatus("P");
            generalParameterRepository.save(generalParameter);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("General parameter created successfully");
            serviceStatus.setResult(generalParameter);
        } catch (Exception e) {
            logger.error("Error creating general parameter", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error creating general parameter: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping
    public ServiceStatus update(@RequestBody GeneralParameter generalParameter) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            generalParameter.setMakerTimestamp(new Date());
            generalParameterRepository.save(generalParameter);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("General parameter updated successfully");
            serviceStatus.setResult(generalParameter);
        } catch (Exception e) {
            logger.error("Error updating general parameter", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error updating general parameter: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/getAll")
    public ServiceStatus getAll(@RequestParam Integer legalEntityCode,
                                @RequestParam(defaultValue = "0") int start,
                                @RequestParam(defaultValue = "10") int length,
                                @RequestParam(defaultValue = "1") int draw) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            var parameters = generalParameterRepository.findByLegalEntityCode(legalEntityCode);
            serviceStatus.setStatus("success");
            serviceStatus.setResult(parameters);
            serviceStatus.setDraw(draw);
        } catch (Exception e) {
            logger.error("Error fetching general parameters", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching general parameters: " + e.getMessage());
        }
        return serviceStatus;
    }

    @GetMapping("/get")
    public ServiceStatus get(@RequestParam Integer legalEntityCode,
                             @RequestParam String parameterCode) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<GeneralParameter> parameter = generalParameterRepository
                    .findByLegalEntityCodeAndParameterCode(legalEntityCode, parameterCode);
            if (parameter.isPresent()) {
                serviceStatus.setStatus("success");
                serviceStatus.setResult(parameter.get());
            } else {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("General parameter not found");
            }
        } catch (Exception e) {
            logger.error("Error fetching general parameter", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error fetching general parameter: " + e.getMessage());
        }
        return serviceStatus;
    }

    @DeleteMapping("/delete/{legalEntityCode}/{parameterCode}/{makerId}")
    public ServiceStatus delete(@PathVariable Integer legalEntityCode,
                                @PathVariable String parameterCode,
                                @PathVariable String makerId) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<GeneralParameter> parameter = generalParameterRepository
                    .findByLegalEntityCodeAndParameterCode(legalEntityCode, parameterCode);
            if (parameter.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("General parameter not found");
                return serviceStatus;
            }

            GeneralParameter dbParam = parameter.get();
            dbParam.setStatus("D");
            dbParam.setMakerTimestamp(new Date());
            dbParam.setMaker(makerId);
            generalParameterRepository.save(dbParam);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("General parameter deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting general parameter", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error deleting general parameter: " + e.getMessage());
        }
        return serviceStatus;
    }

    @PutMapping("/authorize")
    public ServiceStatus authorize(@RequestBody GeneralParameter generalParameter) {
        ServiceStatus serviceStatus = new ServiceStatus();
        try {
            Optional<GeneralParameter> existing = generalParameterRepository
                    .findByLegalEntityCodeAndParameterCode(
                            generalParameter.getLegalEntityCode(), generalParameter.getParamCode());
            if (existing.isEmpty()) {
                serviceStatus.setStatus("failure");
                serviceStatus.setMessage("General parameter not found");
                return serviceStatus;
            }

            GeneralParameter dbParam = existing.get();
            dbParam.setStatus("A");
            dbParam.setCheckerTimestamp(new Date());
            generalParameterRepository.save(dbParam);

            serviceStatus.setStatus("success");
            serviceStatus.setMessage("General parameter authorized successfully");
            serviceStatus.setResult(dbParam);
        } catch (Exception e) {
            logger.error("Error authorizing general parameter", e);
            serviceStatus.setStatus("failure");
            serviceStatus.setMessage("Error authorizing general parameter: " + e.getMessage());
        }
        return serviceStatus;
    }
}
