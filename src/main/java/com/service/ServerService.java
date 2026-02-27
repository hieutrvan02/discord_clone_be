package com.service;

import com.dto.MemberResponse;
import com.dto.ServerRequest;
import com.dto.ServerResponse;
import com.dto.ServerUpdateRequest;
import com.entity.Member;
import com.entity.Server;
import com.entity.User;
import com.repository.MemberRepository;
import com.repository.ServerRepository;
import com.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServerService {
    
    private final ServerRepository serverRepository;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;

    public ServerResponse createServer(ServerRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Server server = Server.builder()
                .name(request.getName())
                .description(request.getDescription())
                .isPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false)
                .owner(user)
                .build();

        Server savedServer = serverRepository.save(server);

        // Táº¡o member cho owner
        Member ownerMember = Member.builder()
                .user(user)
                .server(savedServer)
                .role("owner")
                .build();
        memberRepository.save(ownerMember);

        return mapToServerResponse(savedServer);
    }

    public ServerResponse updateServer(Long serverId, ServerUpdateRequest request, String userEmail) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Kiá»ƒm tra quyá»n: chá»‰ owner má»›i Ä‘Æ°á»£c update
        if (!server.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Only server owner can update server information");
        }

        if (request.getName() != null) {
            server.setName(request.getName());
        }
        if (request.getDescription() != null) {
            server.setDescription(request.getDescription());
        }
        if (request.getIsPrivate() != null) {
            server.setIsPrivate(request.getIsPrivate());
        }

        Server updatedServer = serverRepository.save(server);
        return mapToServerResponse(updatedServer);
    }

    public void deleteServer(Long serverId, String userEmail) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Kiá»ƒm tra quyá»n: chá»‰ owner má»›i Ä‘Æ°á»£c xÃ³a
        if (!server.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Only server owner can delete server");
        }

        // XÃ³a táº¥t cáº£ members trÆ°á»›c
        List<Member> members = memberRepository.findByServer(server);
        memberRepository.deleteAll(members);

        // XÃ³a server
        serverRepository.delete(server);
    }

    public List<ServerResponse> getAllServers() {
        List<Server> servers = serverRepository.findAll();
        return servers.stream()
                .map(this::mapToServerResponse)
                .collect(Collectors.toList());
    }

    public List<ServerResponse> getPublicServers() {
        List<Server> servers = serverRepository.findByIsPrivateFalse();
        return servers.stream()
                .map(this::mapToServerResponse)
                .collect(Collectors.toList());
    }

    public ServerResponse getServerById(Long serverId) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));
        return mapToServerResponse(server);
    }

    public List<ServerResponse> getServersByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Member> userMemberships = memberRepository.findByUser(user);
        List<Server> userServers = userMemberships.stream()
                .map(Member::getServer)
                .collect(Collectors.toList());

        return userServers.stream()
                .map(this::mapToServerResponse)
                .collect(Collectors.toList());
    }

    public ServerResponse addMemberToServer(Long serverId, String userEmail, String role) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Kiá»ƒm tra xem user Ä‘Ã£ lÃ  member chÆ°a
        boolean isAlreadyMember = memberRepository.existsByUserAndServer(user, server);
        if (isAlreadyMember) {
            throw new RuntimeException("User is already a member of this server");
        }

        Member member = Member.builder()
                .user(user)
                .server(server)
                .role(role != null ? role : "member")
                .build();

        memberRepository.save(member);

        return mapToServerResponse(server);
    }

    public ServerResponse removeMemberFromServer(Long serverId, Long userId, String currentUserEmail) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        User userToRemove = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        // Kiá»ƒm tra quyá»n: chá»‰ owner hoáº·c admin má»›i Ä‘Æ°á»£c remove member
        Member currentUserMember = memberRepository.findByUserAndServer(currentUser, server)
                .orElseThrow(() -> new RuntimeException("You are not a member of this server"));

        if (!currentUserMember.getRole().equals("owner") && !currentUserMember.getRole().equals("admin")) {
            throw new RuntimeException("Only owner or admin can remove members");
        }

        // KhÃ´ng cho phÃ©p remove owner
        if (server.getOwner().getId().equals(userId)) {
            throw new RuntimeException("Cannot remove server owner");
        }

        Member memberToRemove = memberRepository.findByUserAndServer(userToRemove, server)
                .orElseThrow(() -> new RuntimeException("User is not a member of this server"));

        memberRepository.delete(memberToRemove);

        return mapToServerResponse(server);
    }

    public ServerResponse updateMemberRole(Long serverId, Long userId, String newRole, String currentUserEmail) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        User userToUpdate = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        // Kiá»ƒm tra quyá»n: chá»‰ owner má»›i Ä‘Æ°á»£c update role
        Member currentUserMember = memberRepository.findByUserAndServer(currentUser, server)
                .orElseThrow(() -> new RuntimeException("You are not a member of this server"));

        if (!currentUserMember.getRole().equals("owner")) {
            throw new RuntimeException("Only owner can update member roles");
        }

        Member memberToUpdate = memberRepository.findByUserAndServer(userToUpdate, server)
                .orElseThrow(() -> new RuntimeException("User is not a member of this server"));

        memberToUpdate.setRole(newRole);
        memberRepository.save(memberToUpdate);

        return mapToServerResponse(server);
    }

    public List<MemberResponse> getServerMembers(Long serverId) {
        Server server = serverRepository.findById(serverId)
                .orElseThrow(() -> new RuntimeException("Server not found"));

        List<Member> members = memberRepository.findByServer(server);
        return members.stream()
                .map(this::mapToMemberResponse)
                .collect(Collectors.toList());
    }

    private ServerResponse mapToServerResponse(Server server) {
        int memberCount = server.getMembers() != null ? server.getMembers().size() : 0;
        
        List<MemberResponse> memberResponses = null;
        if (server.getMembers() != null) {
            memberResponses = server.getMembers().stream()
                    .map(this::mapToMemberResponse)
                    .collect(Collectors.toList());
        }
        
        return ServerResponse.builder()
                .id(server.getId())
                .name(server.getName())
                .description(server.getDescription())
                .isPrivate(server.getIsPrivate())
                .ownerName(server.getOwner() != null
                        ? (server.getOwner().getDisplayName() != null
                            ? server.getOwner().getDisplayName()
                            : server.getOwner().getEmail())
                        : "Unknown")
                .ownerId(server.getOwner() != null ? Long.valueOf(server.getOwner().getId()) : null)
                .createdAt(server.getCreatedAt())
                .updatedAt(server.getUpdatedAt())
                .memberCount(memberCount)
                .members(memberResponses)
                .build();
    }

    private MemberResponse mapToMemberResponse(Member member) {
        return MemberResponse.builder()
                .id(member.getId())
                .userId(Long.valueOf(member.getUser().getId()))
                .userEmail(member.getUser().getEmail())
                .userName(member.getUser().getDisplayName() != null
                        ? member.getUser().getDisplayName()
                        : member.getUser().getEmail())
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
                .build();
    }
} 
