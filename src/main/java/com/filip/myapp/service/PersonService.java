package com.filip.myapp.service;

import com.filip.myapp.dto.PersonDto;
import com.filip.myapp.entity.Person;
import com.filip.myapp.repository.PersonRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public Long createPerson(PersonDto userDto) {
        Person person = new Person();

        person.setName(userDto.name());
        person.setUsername(userDto.username());
        person.setPassword(userDto.password());

        Person person1 = personRepository.save(person);

        return person1.getId();
    }

    public PersonDto getPerson(Long id) {
        Optional<Person> person = personRepository.findById(id);
        return new PersonDto(person.get().getName(), person.get().getUsername(), null);
    }
}
