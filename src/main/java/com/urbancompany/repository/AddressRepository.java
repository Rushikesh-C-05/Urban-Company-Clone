package com.urbancompany.repository;

import com.urbancompany.model.Address;
import com.urbancompany.model.Provider;
import com.urbancompany.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUserOrderByDefaultAddressDescStreetAsc(User user);

    Optional<Address> findByAddressIdAndUser(Long addressId, User user);

    Optional<Address> findByProvider(Provider provider);

    boolean existsByUser(User user);

    boolean existsByUserAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
            User user,
            String street,
            String city,
            String state,
            String pincode,
            String country);

    boolean existsByUserAndAddressIdNotAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
            User user,
            Long addressId,
            String street,
            String city,
            String state,
            String pincode,
            String country);

    boolean existsByProviderAndStreetIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndCountryIgnoreCase(
            Provider provider,
            String street,
            String city,
            String state,
            String pincode,
            String country);

    boolean existsByUserAndDefaultAddressTrue(User user);

    boolean existsByUserAndDefaultAddressTrueAndAddressIdNot(User user, Long addressId);

    @Modifying
    @Query("""
            update Address a
               set a.defaultAddress = false
             where a.user = :user
               and a.defaultAddress = true
            """)
    int clearDefaultAddressForUser(@Param("user") User user);
}
