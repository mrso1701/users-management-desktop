package com.jcaa.usersmanagement.infrastructure.config;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;

import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateVehiculoUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteVehiculoUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllVehiculosUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetVehiculoByVinUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateVehiculoUseCase;
import com.jcaa.usersmanagement.application.service.ConcesionarioQueryService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.CreateVehiculoService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.DeleteVehiculoService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.GetVehiculoService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportExportAndNotifyService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.application.service.UpdateVehiculoService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExporter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ConcesionarioQueryRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.PostgresVehiculoRepositoryAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ConcesionarioQueryController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.VehiculoController;

import jakarta.validation.Validator;

public final class DependencyContainer {
        private static final String DB_HOST = "db.host";
        private static final String DB_PORT = "db.port";
        private static final String DB_NAME = "db.name";
        private static final String DB_USER = "db.username";
        private static final String DB_PASSWORD = "db.password";

        private static final String SMTP_HOST = "smtp.host";
        private static final String SMTP_PORT = "smtp.port";
        private static final String SMTP_USER = "smtp.username";
        private static final String SMTP_PASSWORD = "smtp.password";
        private static final String SMTP_FROM = "smtp.from.address";
        private static final String SMTP_FROM_NAME = "smtp.from.name";

        private final VehiculoController vehiculoController;
        private final UserController userController;
        private final ConcesionarioQueryController concesionarioQueryController;

        public DependencyContainer() {
                final AppProperties properties = new AppProperties();
                final DatabaseConfig databaseConfig = buildDatabaseConfig(properties);

                final Connection connection = DatabaseConnectionFactory.createConnection(databaseConfig);
                final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

                final PostgresVehiculoRepositoryAdapter vehiculoRepository = new PostgresVehiculoRepositoryAdapter(
                                connection);

                final ConcesionarioQueryRepositoryMySQL queryRepository = new ConcesionarioQueryRepositoryMySQL(
                                databaseConfig);
                final ConcesionarioQueryService queryService = new ConcesionarioQueryService(queryRepository);

                final JavaMailEmailSenderAdapter emailSender = new JavaMailEmailSenderAdapter(
                                buildSmtpConfig(properties));
                final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

                final ReportExportAndNotifyService reportExportService = new ReportExportAndNotifyService(
                                List.of(
                                                new JsonReportExporter(),
                                                new ExcelReportExporter(),
                                                new PdfReportExporter()),
                                emailSender,
                                Path.of("reports"));
                this.concesionarioQueryController = new ConcesionarioQueryController(queryService, reportExportService);

                final CreateVehiculoUseCase createVehiculoUseCase = new CreateVehiculoService(vehiculoRepository,
                                vehiculoRepository);
                final GetVehiculoByVinUseCase getVehiculoByVinUseCase = new GetVehiculoService(vehiculoRepository,
                                vehiculoRepository);
                final GetAllVehiculosUseCase getAllVehiculosUseCase = new GetVehiculoService(vehiculoRepository,
                                vehiculoRepository);
                final UpdateVehiculoUseCase updateVehiculoUseCase = new UpdateVehiculoService(vehiculoRepository,
                                vehiculoRepository);
                final DeleteVehiculoUseCase deleteVehiculoUseCase = new DeleteVehiculoService(vehiculoRepository);

                this.vehiculoController = new VehiculoController(
                                createVehiculoUseCase,
                                getVehiculoByVinUseCase,
                                getAllVehiculosUseCase,
                                updateVehiculoUseCase,
                                deleteVehiculoUseCase);

                final Validator validator = ValidatorProvider.buildValidator();

                final CreateUserUseCase createUserUseCase = new CreateUserService(userRepository, userRepository,
                                emailNotification, validator);
                final UpdateUserUseCase updateUserUseCase = new UpdateUserService(
                                userRepository, userRepository, userRepository, emailNotification, validator);
                final DeleteUserUseCase deleteUserUseCase = new DeleteUserService(userRepository, userRepository,
                                validator);
                final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
                final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
                final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

                this.userController = new UserController(
                                createUserUseCase,
                                updateUserUseCase,
                                deleteUserUseCase,
                                getUserByIdUseCase,
                                getAllUsersUseCase,
                                loginUseCase);
        }

        public VehiculoController vehiculoController() {
                return vehiculoController;
        }

        public UserController userController() {
                return userController;
        }

        public ConcesionarioQueryController concesionarioQueryController() {
                return concesionarioQueryController;
        }

        private static DatabaseConfig buildDatabaseConfig(final AppProperties properties) {
                return new DatabaseConfig(
                                properties.get(DB_HOST),
                                properties.getInt(DB_PORT),
                                properties.get(DB_NAME),
                                properties.get(DB_USER),
                                properties.get(DB_PASSWORD));
        }

        private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
                return new SmtpConfig(
                                properties.get(SMTP_HOST),
                                properties.getInt(SMTP_PORT),
                                properties.get(SMTP_USER),
                                properties.get(SMTP_PASSWORD),
                                properties.get(SMTP_FROM),
                                properties.get(SMTP_FROM_NAME));
        }
}