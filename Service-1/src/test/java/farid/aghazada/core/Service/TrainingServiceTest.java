package farid.aghazada.core.Service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import farid.aghazada.core.DTO.Training.TrainingCreationDto;
import farid.aghazada.core.DTO.Workload.ActionType;
import farid.aghazada.core.Entity.Trainee;
import farid.aghazada.core.Entity.Trainer;
import farid.aghazada.core.Entity.Training;
import farid.aghazada.core.Entity.User;
import farid.aghazada.core.Exception.TrainingNotFoundException;
import farid.aghazada.core.Exception.UserNotFoundException;
import farid.aghazada.core.Messaging.WorkloadEventPublisher;
import farid.aghazada.core.Repository.TraineeRepository;
import farid.aghazada.core.Repository.TrainerRepository;
import farid.aghazada.core.Repository.TrainingRepository;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private TraineeRepository traineeRepository;
    @Mock
    private GymMetricsService gymMetricsService;
    @Mock
    private WorkloadEventPublisher workloadEventPublisher;

    @InjectMocks
    private TrainingService trainingService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private User createUser(String username, String firstName, String lastName) {
        User user = new User();
        user.setUsername(username);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(true);
        user.setRole("ROLE_TRAINER");
        user.setTokenVersion(0);
        return user;
    }

    private Trainer createTrainer(String username, String firstName, String lastName) {
        Trainer trainer = new Trainer();
        trainer.setUser(createUser(username, firstName, lastName));
        return trainer;
    }

    private Trainee createTrainee(String username) {
        User user = new User();
        user.setUsername(username);
        user.setFirstName("Trainee");
        user.setLastName("User");
        user.setActive(true);
        user.setRole("ROLE_TRAINEE");
        user.setTokenVersion(0);
        Trainee trainee = new Trainee();
        trainee.setUser(user);
        return trainee;
    }

    private Training createTraining(Trainer trainer, Trainee trainee) {
        Training training = new Training();
        training.setTrainer(trainer);
        training.setTrainee(trainee);
        training.setTrainingName("Morning Cardio");
        training.setTrainingDate(LocalDate.of(2026, 7, 1));
        training.setTrainingDuration(60L);
        return training;
    }

    private void setAuthenticatedUser(String username) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null));
    }

    // ─── createTraining ───────────────────────────────────────────────────────────

    @Test
    void createTrainingSavesWhenBothEntitiesExist() {
        TrainingCreationDto dto = new TrainingCreationDto(
                "jane.doe", "john.smith", "Morning Cardio", LocalDate.of(2026, 1, 1), 60L);

        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");

        when(trainerRepository.findByUserUsername("john.smith")).thenReturn(Optional.of(trainer));
        when(traineeRepository.findByUserUsername("jane.doe")).thenReturn(Optional.of(trainee));

        trainingService.createTraining(dto);

        verify(trainingRepository).save(any(Training.class));
        verify(gymMetricsService).incrementTrainingsCreated();
    }

    @Test
    void createTrainingThrowsWhenTrainerNotFound() {
        TrainingCreationDto dto = new TrainingCreationDto(
                "jane.doe", "john.smith", "A", LocalDate.now(), 30L);

        when(trainerRepository.findByUserUsername("john.smith")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.createTraining(dto))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("john.smith");
    }

    @Test
    void createTrainingThrowsWhenTraineeNotFound() {
        TrainingCreationDto dto = new TrainingCreationDto(
                "jane.doe", "john.smith", "A", LocalDate.now(), 30L);

        when(trainerRepository.findByUserUsername("john.smith")).thenReturn(Optional.of(new Trainer()));
        when(traineeRepository.findByUserUsername("jane.doe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.createTraining(dto))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("jane.doe");
    }

    // ─── createTrainingAndWorkload ────────────────────────────────────────────────

    @Test
    void createTrainingAndWorkloadSavesAndSendsAddWorkload() {
        TrainingCreationDto dto = new TrainingCreationDto(
                "jane.doe", "john.smith", "Morning Cardio", LocalDate.of(2026, 7, 1), 60L);

        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");

        when(trainerRepository.findByUserUsername("john.smith")).thenReturn(Optional.of(trainer));
        when(traineeRepository.findByUserUsername("jane.doe")).thenReturn(Optional.of(trainee));

        trainingService.createTrainingAndWorkload(dto);

        verify(trainingRepository).save(any(Training.class));
        verify(workloadEventPublisher).publish(argThat(workload ->
                workload.trainerUsername().equals("john.smith")
                        && workload.actionType() == ActionType.ADD
                        && workload.trainingDuration() == 60L
        ));
    }

    // ─── deleteTraining ───────────────────────────────────────────────────────────

    @Test
    void deleteTrainingDeletesWhenAuthenticatedAsTrainer() {
        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");
        Training training = createTraining(trainer, trainee);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        setAuthenticatedUser("john.smith");

        trainingService.deleteTraining(1L);

        verify(trainingRepository).delete(training);
    }

    @Test
    void deleteTrainingDeletesWhenAuthenticatedAsTrainee() {
        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");
        Training training = createTraining(trainer, trainee);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        setAuthenticatedUser("jane.doe");

        trainingService.deleteTraining(1L);

        verify(trainingRepository).delete(training);
    }

    @Test
    void deleteTrainingThrowsWhenTrainingNotFound() {
        when(trainingRepository.findById(999L)).thenReturn(Optional.empty());
        setAuthenticatedUser("john.smith");

        assertThatThrownBy(() -> trainingService.deleteTraining(999L))
                .isInstanceOf(TrainingNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deleteTrainingThrowsWhenUserIsNotOwner() {
        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");
        Training training = createTraining(trainer, trainee);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        setAuthenticatedUser("unauthorized.user");

        assertThatThrownBy(() -> trainingService.deleteTraining(1L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not authorized");

        verify(trainingRepository, never()).delete(any());
    }

    // ─── deleteTrainingAndWorkload ────────────────────────────────────────────────

    @Test
    void deleteTrainingAndWorkloadDeletesAndSendsDeleteWorkload() {
        Trainer trainer = createTrainer("john.smith", "John", "Smith");
        Trainee trainee = createTrainee("jane.doe");
        Training training = createTraining(trainer, trainee);

        when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
        setAuthenticatedUser("john.smith");

        trainingService.deleteTrainingAndWorkload(1L);

        verify(trainingRepository).delete(training);
        verify(workloadEventPublisher).publish(argThat(workload ->
                workload.trainerUsername().equals("john.smith")
                        && workload.actionType() == ActionType.DELETE
                        && workload.trainingDuration() == 60L
                        && workload.trainingDate().equals("2026-07-01")
        ));
    }
}
