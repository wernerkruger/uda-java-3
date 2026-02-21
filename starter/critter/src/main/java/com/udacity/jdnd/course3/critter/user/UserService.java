package com.udacity.jdnd.course3.critter.user;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;

    public UserService(CustomerRepository customerRepository,
                       EmployeeRepository employeeRepository,
                       PetRepository petRepository) {
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
    }

    @Transactional
    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    /**
     * Returns the owner (customer) of the pet with the given id.
     */
    public Customer getOwnerByPetId(Long petId) {
        Pet pet = petRepository.findById(petId).orElse(null);
        return pet != null ? pet.getOwner() : null;
    }

    @Transactional
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }

    @Transactional
    public void setEmployeeAvailability(Long employeeId, Set<DayOfWeek> daysAvailable) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee != null) {
            employee.setDaysAvailable(daysAvailable);
            employeeRepository.save(employee);
        }
    }

    /**
     * Find employees who are available on the given date and have all requested skills.
     */
    public List<Employee> findEmployeesForService(LocalDate date, Set<EmployeeSkill> skills) {
        if (date == null || skills == null || skills.isEmpty()) {
            return List.of();
        }
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        List<Employee> available = employeeRepository.findByDaysAvailableContaining(dayOfWeek);
        return available.stream()
                .filter(emp -> emp.getSkills().containsAll(skills))
                .collect(Collectors.toList());
    }
}
