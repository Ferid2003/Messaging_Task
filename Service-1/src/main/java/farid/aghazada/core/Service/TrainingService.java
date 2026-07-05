package farid.aghazada.core.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import farid.aghazada.core.DTO.Training.TrainingCreationDto;
import farid.aghazada.core.DTO.Workload.ActionType;
import farid.aghazada.core.DTO.Workload.WorkloadCreationDto;
import farid.aghazada.core.Entity.Trainee;
import farid.aghazada.core.Entity.Trainer;
import farid.aghazada.core.Entity.Training;
import farid.aghazada.core.Exception.TrainingNotFoundException;
import farid.aghazada.core.Exception.UserNotFoundException;
import farid.aghazada.core.Messaging.WorkloadEventPublisher;
import farid.aghazada.core.Repository.TraineeRepository;
import farid.aghazada.core.Repository.TrainerRepository;
import farid.aghazada.core.Repository.TrainingRepository;

@Service
public class TrainingService {

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private GymMetricsService gymMetricsService;

    @Autowired
    private WorkloadEventPublisher workloadEventPublisher;

    @Transactional
    public Trainer createTraining(TrainingCreationDto dto) {
        Trainer trainer = trainerRepository.findByUserUsername(dto.trainerUsername())
                .orElseThrow(() -> new UserNotFoundException("Trainer with username " + dto.trainerUsername() + " not found"));

        Trainee trainee = traineeRepository.findByUserUsername(dto.traineeUsername())
                .orElseThrow(() -> new UserNotFoundException("Trainee with username " + dto.traineeUsername() + " not found"));
            
        Training training = TrainingCreationDto.toTraining(dto, trainer, trainee);

        trainingRepository.save(training);

        gymMetricsService.incrementTrainingsCreated();

        return trainer;
    }

    private void createWorkload(String date, Long duration, Trainer trainer, ActionType actionType) {
        WorkloadCreationDto workloadCreationDto = new WorkloadCreationDto(
                trainer.getUser().getUsername(),
                trainer.getUser().getFirstName(),
                trainer.getUser().getLastName(),
                trainer.getUser().isActive(),
                date,
                duration,
                actionType
        );

        workloadEventPublisher.publish(workloadCreationDto);
    }

    public void createTrainingAndWorkload(TrainingCreationDto dto) {
        Trainer trainer = createTraining(dto);
        createWorkload(dto.date().toString(), dto.duration(), trainer, ActionType.ADD);
    }

    @Transactional
    public Training deleteTraining(Long trainingId) {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new TrainingNotFoundException("Training with id " + trainingId + " not found"));

        String authenticatedUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        Trainer trainer = training.getTrainer();

        if (!trainer.getUser().getUsername().equals(authenticatedUsername)
                && !training.getTrainee().getUser().getUsername().equals(authenticatedUsername)) {
            throw new IllegalArgumentException("You are not authorized to delete this training");
        }

        trainingRepository.delete(training);

        return training;
    }

    private void deleteWorkload(Training training) {
        createWorkload(
                training.getTrainingDate().toString(),
                training.getTrainingDuration(),
                training.getTrainer(),
                ActionType.DELETE
        );
    }

    public void deleteTrainingAndWorkload(Long id) {
        Training training = deleteTraining(id);
        deleteWorkload(training);
    }

}
