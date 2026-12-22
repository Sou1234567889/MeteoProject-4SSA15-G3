package tn.esprit.UsersService.controllers;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.UsersService.dto.RoleDTO;
import tn.esprit.UsersService.enums.NomRole;
import tn.esprit.UsersService.services.IRoleService;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final IRoleService roleService;

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleDTO addRole(
            @Valid @RequestBody RoleDTO request) {

        return roleService.addRole(request);
    }

    // READ ALL
    @GetMapping
    public List<RoleDTO> getAllRoles() {

        return roleService.getAllRoles();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public RoleDTO getRoleById(@PathVariable Long id) {

        return roleService.getRoleById(id);
    }

    // READ BY NOM
    @GetMapping("/nom/{nom}")
    public RoleDTO getRoleByNom(
            @PathVariable NomRole nom) {

        return roleService.getRoleByNom(nom);
    }

    // UPDATE
    @PutMapping("/{id}")
    public RoleDTO updateRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleDTO request) {

        return roleService.updateRole(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable Long id) {

        roleService.deleteRole(id);
    }
}