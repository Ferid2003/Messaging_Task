package farid.aghazada.core.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import farid.aghazada.core.Repository.TraineeRepository;
import farid.aghazada.core.Repository.TrainerRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

@ExtendWith(MockitoExtension.class)
class GymMetricsServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    private MeterRegistry registry;
    private GymMetricsService gymMetricsService;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        gymMetricsService = new GymMetricsService(registry, trainerRepository, traineeRepository);
    }

    @Test
    void incrementTrainerRegistrationsIncreasesCounter() {
        gymMetricsService.incrementTrainerRegistrations();
        gymMetricsService.incrementTrainerRegistrations();

        assertThat(registry.counter("gym.trainers.registrations.total").count()).isEqualTo(2.0);
    }

    @Test
    void incrementTraineeRegistrationsIncreasesCounter() {
        gymMetricsService.incrementTraineeRegistrations();

        assertThat(registry.counter("gym.trainees.registrations.total").count()).isEqualTo(1.0);
    }

    @Test
    void incrementTrainingsCreatedIncreasesCounter() {
        gymMetricsService.incrementTrainingsCreated();
        gymMetricsService.incrementTrainingsCreated();
        gymMetricsService.incrementTrainingsCreated();

        assertThat(registry.counter("gym.trainings.created.total").count()).isEqualTo(3.0);
    }

    @Test
    void incrementAuthFailuresIncreasesCounter() {
        gymMetricsService.incrementAuthFailures();

        assertThat(registry.counter("gym.authentication.failures.total").count()).isEqualTo(1.0);
    }

    @Test
    void updateGaugesRefreshesFromRepositories() {
        when(trainerRepository.countByUserIsActive(true)).thenReturn(5L);
        when(traineeRepository.countByUserIsActive(true)).thenReturn(10L);

        gymMetricsService.updateGauges();

        assertThat(registry.get("gym.active.trainers").gauge().value()).isEqualTo(5.0);
        assertThat(registry.get("gym.active.trainees").gauge().value()).isEqualTo(10.0);
    }
}
