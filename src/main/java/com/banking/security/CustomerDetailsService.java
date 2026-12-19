

package com.banking.security;

import com.banking.dao.CustomerDAO;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Service
public class CustomerDetailsService implements UserDetailsService {

    private final CustomerDAO customerDAO;

    public CustomerDetailsService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        try {

            UserDetails user = customerDAO.findByEmail(email.trim());

            if (user == null) {
                throw new UsernameNotFoundException(
                        "Customer not found or account is inactive."
                );
            }

            return user;

        } catch (SQLException e) {

            throw new UsernameNotFoundException(
                    "Unable to access customer database.", e
            );
        }
    }
}
