package com.mgm.college_placement_backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.mgm.college_placement_backend.dto.PortalDtos.StudentResumeResponseDTO;
import com.mgm.college_placement_backend.entity.Student;
import com.mgm.college_placement_backend.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
public class StudentResumeService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private final StudentRepository studentRepository;
    private final Cloudinary cloudinary;

    public StudentResumeService(
            StudentRepository studentRepository,
            Cloudinary cloudinary
    ) {
        this.studentRepository = studentRepository;
        this.cloudinary = cloudinary;
    }

    @Transactional
    public StudentResumeResponseDTO uploadResume(
            String email,
            MultipartFile file
    ) {

        validateResume(file);

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student account not found.")
                );

        String oldPublicId = student.getResumePublicId();

        try {
            String publicId = "college-placement/resumes/"
                    + UUID.randomUUID();

            // Cloudinary supports PDF uploads as image resources.
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "image",
                            "public_id", publicId,
                            "overwrite", true
                    )
            );

            String resumeUrl = (String) uploadResult.get("secure_url");
            String uploadedPublicId = (String) uploadResult.get("public_id");

            if (resumeUrl == null || uploadedPublicId == null) {
                throw new IllegalStateException(
                        "Cloudinary did not return the uploaded resume details."
                );
            }

            student.setResumeUrl(resumeUrl);
            student.setResumePublicId(uploadedPublicId);

            studentRepository.save(student);

            // Delete the previous resume after the new one is saved.
            if (oldPublicId != null && !oldPublicId.isBlank()) {
                try {
                    cloudinary.uploader().destroy(
                            oldPublicId,
                            ObjectUtils.asMap("resource_type", "image")
                    );
                } catch (IOException exception) {
                    // The new resume is already saved; cleanup can be retried.
                }
            }

            StudentResumeResponseDTO response = new StudentResumeResponseDTO();
            response.setMessage("Resume uploaded successfully.");
            response.setResumeUrl(resumeUrl);

            return response;

        } catch (IOException exception) {
            throw new RuntimeException(
                    "Unable to upload resume to Cloudinary.",
                    exception
            );
        }
    }

    public StudentResumeResponseDTO getResume(String email) {

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student account not found.")
                );

        StudentResumeResponseDTO response = new StudentResumeResponseDTO();

        if (student.getResumeUrl() == null || student.getResumeUrl().isBlank()) {
            response.setMessage("No resume uploaded yet.");
            response.setResumeUrl(null);
            return response;
        }

        response.setMessage("Resume retrieved successfully.");
        response.setResumeUrl(student.getResumeUrl());

        return response;
    }

    private void validateResume(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a resume PDF.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Resume file size must not exceed 5 MB."
            );
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed.");
        }

        try {
            byte[] content = file.getBytes();

            // PDF files begin with the %PDF- signature.
            if (content.length < 5
                    || content[0] != '%'
                    || content[1] != 'P'
                    || content[2] != 'D'
                    || content[3] != 'F'
                    || content[4] != '-') {

                throw new IllegalArgumentException(
                        "The uploaded file is not a valid PDF."
                );
            }

        } catch (IOException exception) {
            throw new RuntimeException("Unable to read the uploaded file.", exception);
        }
    }
}