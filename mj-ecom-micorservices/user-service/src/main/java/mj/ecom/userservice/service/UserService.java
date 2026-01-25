package mj.ecom.userservice.service;

import lombok.extern.slf4j.Slf4j;
import mj.ecom.userservice.dto.AddressDTO;
import mj.ecom.userservice.dto.UserRequest;
import mj.ecom.userservice.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import mj.ecom.userservice.model.Address;
import mj.ecom.userservice.model.User;
import mj.ecom.userservice.model.UserRole;
import mj.ecom.userservice.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final KeyCloakAdmin keyCloakAdmin;

    public List<UserResponse> fetchAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    public void addUser(UserRequest userRequest) {
        // getting keycloak token
        String token = keyCloakAdmin.getAdminAccessToken();
        // create user in keycloak
        String keyCloakUserId = keyCloakAdmin.createUser(token, userRequest);
        log.info("keyCloakUserId: {}", keyCloakUserId);

        User user = new User();
        updateUserFromRequest(user, userRequest);
        user.setKeycloakId(keyCloakUserId);

        // adding user role as default
        UserRole userRole = UserRole.USER;

        // if user request has any specific role it will be assigned
        if (userRequest.getRole() != null) userRole = userRequest.getRole();

        keyCloakAdmin.assignRealmRoleToUser(userRequest.getUserName(), userRole, keyCloakUserId);

        userRepository.save(user);
    }

    public Optional<UserResponse> fetchUser(String id) {
        return userRepository.findById(id)
                .map(this::mapToUserResponse);
    }

    public boolean updateUser(String id, UserRequest updatedUserRequest) {
        return userRepository.findById(id)
                .map(existingUser -> {
                    updateUserFromRequest(existingUser, updatedUserRequest);
                    userRepository.save(existingUser);
                    return true;
                }).orElse(false);
    }

    private void updateUserFromRequest(User user, UserRequest userRequest) {
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();
        user.setUserName(userRequest.getUserName());
        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            user.setPassword(bCryptPasswordEncoder.encode(userRequest.getPassword()));
        }
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        if (userRequest.getAddress() != null) {
            Address address = new Address();
            address.setStreet(userRequest.getAddress().getStreet());
            address.setState(userRequest.getAddress().getState());
            address.setZipcode(userRequest.getAddress().getZipcode());
            address.setCity(userRequest.getAddress().getCity());
            address.setCountry(userRequest.getAddress().getCountry());
            user.setAddress(address);
        }
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(String.valueOf(user.getId()));
        response.setUserName(user.getUserName());
        response.setKeycloakId(user.getKeycloakId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());
        if (user.getAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setStreet(user.getAddress().getStreet());
            addressDTO.setCity(user.getAddress().getCity());
            addressDTO.setState(user.getAddress().getState());
            addressDTO.setCountry(user.getAddress().getCountry());
            addressDTO.setZipcode(user.getAddress().getZipcode());
            response.setAddress(addressDTO);
        }
        if (user.getAddresses() != null) {
            List<AddressDTO> addressDTOs = new ArrayList<>();
            for (Address address : user.getAddresses()) {
                AddressDTO addressDTO = new AddressDTO();
                addressDTO.setStreet(address.getStreet());
                addressDTO.setCity(address.getCity());
                addressDTO.setState(address.getState());
                addressDTO.setCountry(address.getCountry());
                addressDTO.setZipcode(address.getZipcode());
                addressDTOs.add(addressDTO);
            }
            response.setAddresses(addressDTOs);
        }
        return response;
    }

    public Map<String, Object> loginAndGetToken(String username, String password) {
        // Call the Keycloak token endpoint with provided credentials
        Map<String, Object> map = new HashMap<>();
        UserResponse userResponse = userRepository.getUserDetailsByUserName(username);
        String token = keyCloakAdmin.getUserAccessToken(username, password);
        map.put("access_token", token);
        map.put("user", userResponse);
        return map;
    }

    public String addAddressToUser(String userId, Address address) {
        Optional<User> existingUser = userRepository.findById(userId);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            log.info("User found - {}", userId);

            // Get existing list, or create new if null
            List<Address> addresses = user.getAddresses();
            if (addresses == null) {
                addresses = new ArrayList<>();
            }

            // Add new address
            Address newAddress = new Address();
            newAddress.setStreet(address.getStreet());
            newAddress.setState(address.getState());
            newAddress.setZipcode(address.getZipcode());
            newAddress.setCity(address.getCity());
            newAddress.setCountry(address.getCountry());

            addresses.add(newAddress);

            // Save updated user
            user.setAddresses(addresses);
            userRepository.save(user);

            return "Address added to User - " + userId;
        }
        return "User not found - " + userId;
    }
}
