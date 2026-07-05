package farid.aghazada.core.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import farid.aghazada.core.Entity.TrainingType;
import farid.aghazada.core.Repository.TrainingTypeRepository;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceTest {

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @InjectMocks
    private TrainingTypeService trainingTypeService;

    @Test
    void getAllTrainingTypesReturnsAllTypes() {
        TrainingType cardio = new TrainingType();
        TrainingType strength = new TrainingType();
        when(trainingTypeRepository.findAll()).thenReturn(List.of(cardio, strength));

        List<TrainingType> result = trainingTypeService.getAllTrainingTypes();

        assertThat(result).hasSize(2);
    }

    @Test
    void getAllTrainingTypesReturnsEmptyListWhenNoneExist() {
        when(trainingTypeRepository.findAll()).thenReturn(List.of());

        List<TrainingType> result = trainingTypeService.getAllTrainingTypes();

        assertThat(result).isEmpty();
    }
}
