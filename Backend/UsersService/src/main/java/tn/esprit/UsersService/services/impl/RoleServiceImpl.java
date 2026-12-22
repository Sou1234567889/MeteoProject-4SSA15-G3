package tn.esprit.UsersService.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.UsersService.dto.RoleDTO;
import tn.esprit.UsersService.entities.Role;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.repositories.IRoleRepository;
import tn.esprit.UsersService.services.IRoleService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleServiceImpl implements IRoleService {

    private final IRoleRepository roleRepository;

    // CREATE
    @Override
    public RoleDTO addRole(RoleDTO request) {

        if (roleRepository.findByNom(
                request.getNom()).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Role deja existant");
        }

        Role role = Role.builder()
                .nom(request.getNom())
                .permissions(request.getPermissions())
                .build();

        return toDTO(roleRepository.save(role));
    }

    // READ ALL
    @Override
    public List<RoleDTO> getAllRoles() {

        return roleRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // READ BY ID
    @Override
    public RoleDTO getRoleById(Long id) {

        return toDTO(findRole(id));
    }

    // READ BY NOM
    @Override
    public RoleDTO getRoleByNom(NomRole nom) {

        Role role = roleRepository.findByNom(nom)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role introuvable"));

        return toDTO(role);
    }

    // UPDATE
    @Override
    public RoleDTO updateRole(Long id, RoleDTO request) {

        Role role = findRole(id);

        if (role.getNom() != request.getNom()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Modification du nom interdite");
        }

        role.setPermissions(request.getPermissions());

        return toDTO(roleRepository.save(role));
    }

    // DELETE
    @Override
    public void deleteRole(Long id) {

        Role role = findRole(id);

        if (role.getNom() == NomRole.USER
                || role.getNom() == NomRole.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer un role systeme");
        }

        roleRepository.delete(role);
    }

    // RECHERCHE INTERNE
    private Role findRole(Long id) {

        return roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Role introuvable"));
    }

    // ENTITY VERS DTO
    private RoleDTO toDTO(Role role) {

        return RoleDTO.builder()
                .id(role.getId())
                .nom(role.getNom())
                .permissions(role.getPermissions())
                .build();
    }
}