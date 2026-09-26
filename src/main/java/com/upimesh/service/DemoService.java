package com.upimesh.service;

import com.upimesh.model.Account;
import com.upimesh.model.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import com.upimesh.service.MeshSimulatorService;
import com.upimesh.service.VirtualDevice;

@Service
public class DemoService implements CommandLineRunner {

    private final AccountRepository accountRepository;

    private final MeshSimulatorService meshSimulatorService;

    public DemoService(
            AccountRepository accountRepository,
            MeshSimulatorService meshSimulatorService
    ) {
        this.accountRepository = accountRepository;
        this.meshSimulatorService = meshSimulatorService;
    }

    @Override
    public void run(String... args) {

        if (accountRepository.count() == 0) {

            accountRepository.save(
                    new Account("alice", "Alice", 1000.0)
            );

            accountRepository.save(
                    new Account("bob", "Bob", 1000.0)
            );

            accountRepository.save(
                    new Account("charlie", "Charlie", 1000.0)
            );
        }


        if (meshSimulatorService.getDevices().isEmpty()) {

            VirtualDevice phone1 =
                    new VirtualDevice("phone-1", false);

            VirtualDevice phone2 =
                    new VirtualDevice("phone-2", false);

            VirtualDevice bridge =
                    new VirtualDevice("bridge-1", true);

            phone1.addNeighbor(phone2);
            phone2.addNeighbor(bridge);


            meshSimulatorService.addDevice(phone1);
            meshSimulatorService.addDevice(phone2);
            meshSimulatorService.addDevice(bridge);
        }
    }
}