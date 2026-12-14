package com.example.demo.service.data_export;

import com.example.demo.model.*;
import com.example.demo.model.drivers.*;
import com.example.demo.model.images.*;
import com.example.demo.model.vehicle.*;
import com.example.demo.repository.*;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class DatabaseExportService {

    // Repositories
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final ProjectRepository projectRepository;
    private final CargoTypeRepository cargoTypeRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private final OwnerRepository ownerRepository;
    private final DriverRepository driverRepository;
    private final WeighingTransactionRepository transactionRepository;
    private final WeighingDetailRepository detailRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public byte[] exportAllToZip() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {

            // Export each entity type
            addCsvToZip(zos, "users.csv", exportUsers());
            addCsvToZip(zos, "roles.csv", exportRoles());
            addCsvToZip(zos, "user_roles.csv", exportUserRoles());
            addCsvToZip(zos, "customers.csv", exportCustomers());
            addCsvToZip(zos, "suppliers.csv", exportSuppliers());
            addCsvToZip(zos, "projects.csv", exportProjects());
            addCsvToZip(zos, "cargo_types.csv", exportCargoTypes());
            addCsvToZip(zos, "vehicle_types.csv", exportVehicleTypes());
            addCsvToZip(zos, "owners.csv", exportOwners());
            addCsvToZip(zos, "vehicles.csv", exportVehicles());
            addCsvToZip(zos, "drivers.csv", exportDrivers());
            addCsvToZip(zos, "weighing_transactions.csv", exportTransactions());
            addCsvToZip(zos, "weighing_details.csv", exportWeighingDetails());

            zos.finish();
        }
        return baos.toByteArray();
    }

    private void addCsvToZip(ZipOutputStream zos, String fileName, byte[] csvData) throws IOException {
        ZipEntry entry = new ZipEntry(fileName);
        zos.putNextEntry(entry);
        zos.write(csvData);
        zos.closeEntry();
    }

    // Export Users
    private byte[] exportUsers() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // BOM for Excel UTF-8
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");


        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Company ID", "First Name", "Last Name", "Username", "Active"};
            csvWriter.writeNext(header);

            List<User> users = userRepository.findAll();
            for (User user : users) {
                String[] data = {
                        String.valueOf(user.getId()),
                        user.getUserCompanyId() != null ? user.getUserCompanyId() : "",
                        user.getFirstName() != null ? user.getFirstName() : "",
                        user.getLastName() != null ? user.getLastName() : "",
                        user.getUsername() != null ? user.getUsername() : "",
                        String.valueOf(user.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Roles
    private byte[] exportRoles() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name"};
            csvWriter.writeNext(header);

            List<Role> roles = roleRepository.findAll();
            for (Role role : roles) {
                String[] data = {
                        String.valueOf(role.getId()),
                        role.getName() != null ? role.getName() : ""
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export User-Role relationships
    private byte[] exportUserRoles() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"User ID", "Username", "Role ID", "Role Name"};
            csvWriter.writeNext(header);

            List<User> users = userRepository.findAll();
            for (User user : users) {
                if (user.getRoles() != null) {
                    for (Role role : user.getRoles()) {
                        String[] data = {
                                String.valueOf(user.getId()),
                                user.getUsername(),
                                String.valueOf(role.getId()),
                                role.getName()
                        };
                        csvWriter.writeNext(data);
                    }
                }
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Customers
    private byte[] exportCustomers() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Phone", "Address", "Active"};
            csvWriter.writeNext(header);

            List<Customer> customers = customerRepository.findAll();
            for (Customer customer : customers) {
                String[] data = {
                        String.valueOf(customer.getId()),
                        customer.getName() != null ? customer.getName() : "",
                        customer.getPhone() != null ? customer.getPhone() : "",
                        customer.getAddress() != null ? customer.getAddress() : "",
                        String.valueOf(customer.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Suppliers
    private byte[] exportSuppliers() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Active"};
            csvWriter.writeNext(header);

            List<Supplier> suppliers = supplierRepository.findAll();
            for (Supplier supplier : suppliers) {
                String[] data = {
                        String.valueOf(supplier.getId()),
                        supplier.getName() != null ? supplier.getName() : "",
                        String.valueOf(supplier.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Projects
    private byte[] exportProjects() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Active"};
            csvWriter.writeNext(header);

            List<Project> projects = projectRepository.findAll();
            for (Project project : projects) {
                String[] data = {
                        String.valueOf(project.getId()),
                        project.getName() != null ? project.getName() : "",
                        String.valueOf(project.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export CargoTypes
    private byte[] exportCargoTypes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Active"};
            csvWriter.writeNext(header);

            List<CargoType> cargoTypes = cargoTypeRepository.findAll();
            for (CargoType cargoType : cargoTypes) {
                String[] data = {
                        String.valueOf(cargoType.getId()),
                        cargoType.getName() != null ? cargoType.getName() : "",
                        String.valueOf(cargoType.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export VehicleTypes
    private byte[] exportVehicleTypes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Initial Weight", "Active"};
            csvWriter.writeNext(header);

            List<VehicleType> vehicleTypes = vehicleTypeRepository.findAll();
            for (VehicleType vehicleType : vehicleTypes) {
                String[] data = {
                        String.valueOf(vehicleType.getId()),
                        vehicleType.getName() != null ? vehicleType.getName() : "",
                        String.valueOf(vehicleType.getInitialWeight()),
                        String.valueOf(vehicleType.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Owners
    private byte[] exportOwners() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Name", "Active"};
            csvWriter.writeNext(header);

            List<Owner> owners = ownerRepository.findAll();
            for (Owner owner : owners) {
                String[] data = {
                        String.valueOf(owner.getId()),
                        owner.getName() != null ? owner.getName() : "",
                        String.valueOf(owner.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Vehicles
    private byte[] exportVehicles() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Plate Number", "Vehicle Code", "Vehicle Type", "Owner", "Supplier", "Project", "Active"};
            csvWriter.writeNext(header);

            List<Vehicle> vehicles = vehicleRepository.findAll();
            for (Vehicle vehicle : vehicles) {
                String[] data = {
                        String.valueOf(vehicle.getVehicleId()),
                        vehicle.getPlateNumber() != null ? vehicle.getPlateNumber() : "",
                        vehicle.getVehicleCode() != null ? vehicle.getVehicleCode() : "",
                        vehicle.getVehicleType() != null ? vehicle.getVehicleType().getName() : "",
                        vehicle.getOwner() != null ? vehicle.getOwner().getName() : "",
                        vehicle.getSupplier() != null ? vehicle.getSupplier().getName() : "",
                        vehicle.getProject() != null ? vehicle.getProject().getName() : "",
                        String.valueOf(vehicle.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Drivers (includes both Company and Supplier drivers)
    private byte[] exportDrivers() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Type", "Name", "Phone Number", "License Number", "Company ID", "Supplier", "Active"};
            csvWriter.writeNext(header);

            List<Driver> drivers = driverRepository.findAll();
            for (Driver driver : drivers) {
                String driverType = "";
                String companyId = "";
                String supplierName = "";

                if (driver instanceof CompanyDriver) {
                    driverType = "COMPANY";
                    companyId = ((CompanyDriver) driver).getCompanyId() != null ? ((CompanyDriver) driver).getCompanyId() : "";
                } else if (driver instanceof SupplierDriver) {
                    driverType = "SUPPLIER";
                    SupplierDriver supplierDriver = (SupplierDriver) driver;
                    supplierName = supplierDriver.getSupplier() != null ? supplierDriver.getSupplier().getName() : "";
                }

                String[] data = {
                        String.valueOf(driver.getId()),
                        driverType,
                        driver.getName() != null ? driver.getName() : "",
                        driver.getPhoneNumber() != null ? driver.getPhoneNumber() : "",
                        driver.getLicenseNumber() != null ? driver.getLicenseNumber() : "",
                        companyId,
                        supplierName,
                        String.valueOf(driver.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }

    // Export Weighing Transactions
    private byte[] exportTransactions() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Transaction Type", "Driver", "Customer", "Cargo Type", "Project", "User", "Notes", "Net Weight", "Active"};
            csvWriter.writeNext(header);

            List<WeighingTransaction> transactions = transactionRepository.findAll();
            for (WeighingTransaction transaction : transactions) {
                String[] data = {
                        String.valueOf(transaction.getId()),
                        transaction.getType() != null ? transaction.getType().toString() : "",
                        transaction.getDriver() != null ? transaction.getDriver().getName() : "",
                        transaction.getCustomer() != null ? transaction.getCustomer().getName() : "",
                        transaction.getCargoType() != null ? transaction.getCargoType().getName() : "",
                        transaction.getProject() != null ? transaction.getProject().getName() : "",
                        transaction.getUser() != null ? transaction.getUser().getUsername() : "",
                        transaction.getNotes() != null ? transaction.getNotes() : "",
                        transaction.getNetWeight() != null ? String.valueOf(transaction.getNetWeight()) : "0",
                        String.valueOf(transaction.isActive())
                };
                csvWriter.writeNext(data);
            }
        }
        return baos.toByteArray();
    }

    // Export Weighing Details
    private byte[] exportWeighingDetails() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(baos, "UTF-8");
        baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            String[] header = {"ID", "Transaction ID", "Vehicle Plate", "First Weight", "First Weight Time",
                    "Second Weight", "Second Weight Time", "Net Weight"};
            csvWriter.writeNext(header);

            List<WeighingDetail> details = detailRepository.findAll();
            for (WeighingDetail detail : details) {
                String[] data = {
                        String.valueOf(detail.getId()),
                        detail.getTransaction() != null ? String.valueOf(detail.getTransaction().getId()) : "",
                        detail.getVehicle() != null ? detail.getVehicle().getPlateNumber() : "",
                        String.valueOf(detail.getFirstWeight()),
                        detail.getFirstWeightTime() != null ? detail.getFirstWeightTime().format(DATE_FORMATTER) : "",
                        String.valueOf(detail.getSecondWeight()),
                        detail.getSecondWeightTime() != null ? detail.getSecondWeightTime().format(DATE_FORMATTER) : "",
                        String.valueOf(detail.getNetWeight())
                };
                csvWriter.writeNext(data);
            }
        }
//        writer.flush();
        return baos.toByteArray();
    }
}
