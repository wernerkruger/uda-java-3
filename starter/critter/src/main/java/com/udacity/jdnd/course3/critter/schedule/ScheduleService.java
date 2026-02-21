package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import com.udacity.jdnd.course3.critter.user.Employee;
import com.udacity.jdnd.course3.critter.user.EmployeeRepository;
import com.udacity.jdnd.course3.critter.user.EmployeeSkill;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           EmployeeRepository employeeRepository,
                           PetRepository petRepository) {
        this.scheduleRepository = scheduleRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
    }

    @Transactional
    public Schedule createSchedule(LocalDate date, Set<EmployeeSkill> activities,
                                   List<Long> employeeIds, List<Long> petIds) {
        List<Employee> employees = employeeIds != null
                ? employeeIds.stream()
                    .map(employeeRepository::findById)
                    .filter(opt -> opt.isPresent())
                    .map(opt -> opt.get())
                    .collect(Collectors.toList())
                : new ArrayList<>();
        List<Pet> pets = petIds != null
                ? petIds.stream()
                    .map(petRepository::findById)
                    .filter(opt -> opt.isPresent())
                    .map(opt -> opt.get())
                    .collect(Collectors.toList())
                : new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setDate(date);
        schedule.setActivities(activities != null ? activities : new HashSet<>());
        schedule.setEmployees(employees);
        schedule.setPets(pets);
        return scheduleRepository.save(schedule);
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForEmployee(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee == null) return List.of();
        List<Schedule> list = scheduleRepository.findByEmployeesContaining(employee);
        list.forEach(this::initializeScheduleCollections);
        return list;
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForPet(Long petId) {
        Pet pet = petRepository.findById(petId).orElse(null);
        if (pet == null) return List.of();
        List<Schedule> list = scheduleRepository.findByPetsContaining(pet);
        list.forEach(this::initializeScheduleCollections);
        return list;
    }

    @Transactional(readOnly = true)
    public List<Schedule> getSchedulesForCustomer(Long customerId) {
        List<Schedule> list = scheduleRepository.findByPets_Owner_Id(customerId);
        list.forEach(this::initializeScheduleCollections);
        return list;
    }

    @Transactional(readOnly = true)
    public List<Schedule> getAllSchedules() {
        List<Schedule> list = scheduleRepository.findAll();
        list.forEach(this::initializeScheduleCollections);
        return list;
    }

    private void initializeScheduleCollections(Schedule schedule) {
        schedule.getEmployees().size();
        schedule.getPets().size();
    }
}
