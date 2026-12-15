package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.SkillMapperHelper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillMapperHelper helper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            SkillMapperHelper helper
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.helper = helper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        return developerRepository.findById(id)
                .map(developerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill, String name) {
        String trimmedSkill = helper.requireNonBlank(skill, "skill");
        String trimmedName = helper.trimToNull(name);

        List<Developer> matches = trimmedName != null
                ? developerRepository.getDeveloperBySkillAndName(trimmedSkill, trimmedName)
                : developerRepository.getDeveloperBySkill(trimmedSkill);

        return matches.stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        Developer developer = developerMapper.toEntity(request);

        if (developerRepository.findByEmailOrPhoneNumber(
                developer.getEmail(), developer.getPhoneNumber()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with this email or phoneNumber already exists"
            );
        }

        Developer saved = developerRepository.saveAndFlush(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(id);

        String candidateEmail = helper.requireNonBlank(request.getEmail(), "email");
        String candidatePhone = helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        ensureUniqueContactForUpdate(id, candidateEmail, candidatePhone);

        developerMapper.applyFullUpdate(existing, request);

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer existing = findDeveloperOrThrow(id);

        String candidateEmail = request.isEmailProvided()
                ? helper.requireNonBlank(request.getEmail(), "email")
                : existing.getEmail();
        String candidatePhone = request.isPhoneNumberProvided()
                ? helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber")
                : existing.getPhoneNumber();
        ensureUniqueContactForUpdate(id, candidateEmail, candidatePhone);

        developerMapper.applyPartialUpdate(existing, request);

        Developer saved = developerRepository.saveAndFlush(existing);
        return developerMapper.toResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id
                ));
    }

    private void ensureUniqueContactForUpdate(Long id, String email, String phoneNumber) {
        if (developerRepository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses email: " + email
            );
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses phoneNumber: " + phoneNumber
            );
        }
    }
}
