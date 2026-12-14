@PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
@GetMapping("/{id}")
public ResponseEntity<UserResponse> getUserById(
        @PathVariable Long id) {

    // Existing implementation
}