package com.gymconnect.controller;

import com.gymconnect.config.SecurityConfig.UserPrincipal;
import com.gymconnect.dto.request.ProfileRequest;
import com.gymconnect.dto.request.SessionRequest;
import com.gymconnect.dto.response.MemberDTO;
import com.gymconnect.dto.response.ProgramDTO;
import com.gymconnect.dto.response.SessionDTO;
import com.gymconnect.model.Session;
import com.gymconnect.model.User;
import com.gymconnect.repository.SessionRepository;
import com.gymconnect.repository.UserRepository;
import com.gymconnect.service.MemberService;
import com.gymconnect.service.ProgramService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/member")
public class MemberController {

    private final MemberService memberService;
    private final ProgramService programService;
    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;

    public MemberController(MemberService memberService, ProgramService programService,
                       UserRepository userRepository, SessionRepository sessionRepository) {
        this.memberService = memberService;
        this.programService = programService;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    @GetMapping("/profile")
    public ResponseEntity<MemberDTO> getProfile(Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return ResponseEntity.ok(memberService.getProfile(principal.userId()));
    }

    @PutMapping("/profile")
    public ResponseEntity<MemberDTO> updateProfile(@Valid @RequestBody ProfileRequest request, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return ResponseEntity.ok(memberService.updateProfile(principal.userId(), request));
    }

    @GetMapping("/programs")
    public ResponseEntity<List<ProgramDTO>> getMyPrograms(Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        return ResponseEntity.ok(programService.getProgramsByUserId(principal.userId()));
    }

    @GetMapping("/programs/{id}")
    public ResponseEntity<ProgramDTO> getMyProgramById(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(programService.getProgramById(id));
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<SessionDTO>> getMySessions(Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        List<Session> sessions = sessionRepository.findByUserId(principal.userId());
        return ResponseEntity.ok(sessions.stream()
                .map(s -> SessionDTO.builder()
                        .id(s.getId())
                        .userId(s.getUser().getId())
                        .date(s.getDate())
                        .durationMinutes(s.getDurationMinutes())
                        .notes(s.getNotes())
                        .build())
                .toList());
    }

    @PostMapping("/sessions")
    public ResponseEntity<SessionDTO> logSession(@Valid @RequestBody SessionRequest request, Authentication auth) {
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Session session = Session.builder()
                .user(user)
                .date(request.getDate())
                .durationMinutes(request.getDurationMinutes())
                .notes(request.getNotes())
                .build();

        session = sessionRepository.save(session);
        return ResponseEntity.ok(SessionDTO.builder()
                .id(session.getId())
                .userId(user.getId())
                .date(session.getDate())
                .durationMinutes(session.getDurationMinutes())
                .notes(session.getNotes())
                .build());
    }
}