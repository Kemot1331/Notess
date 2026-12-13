package pl.kemot.notes.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.kemot.notes.model.note.Note;
import pl.kemot.notes.model.note.dto.NoteRequestDto;
import pl.kemot.notes.model.note.dto.NoteResponseDto;
import pl.kemot.notes.repository.NoteRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    private NoteRequestDto dto(String title) {
        NoteRequestDto dto = new NoteRequestDto();
        dto.setTitle(title);
        dto.setDescription("opis");
        dto.setColor("#ffb3ba");
        dto.setPinned(true);
        return dto;
    }

    @Test
    void addNote_assignsNoteToGivenUser() {
        when(noteRepository.save(any(Note.class))).thenAnswer(inv -> {
            Note n = inv.getArgument(0);
            n.setId(10L);
            return n;
        });

        NoteResponseDto result = noteService.addNote(dto("Tytul"), 7L);

        assertEquals(10L, result.getId());
        assertEquals("Tytul", result.getTitle());
        verify(noteRepository).save(argThat(n -> n.getUserId().equals(7L)));
    }

    @Test
    void findNoteById_notOwnedByUser_throwsNotFound() {
        when(noteRepository.findByIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> noteService.findNoteById(1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deleteNoteById_notOwnedByUser_doesNotDelete() {
        when(noteRepository.findByIdAndUserId(1L, 2L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> noteService.deleteNoteById(1L, 2L));

        verify(noteRepository, never()).deleteById(any());
    }

    @Test
    void updateNote_setsUpdatedAtAndNewValues() {
        Note existing = new Note();
        existing.setId(1L);
        existing.setUserId(2L);
        existing.setTitle("Stary");

        when(noteRepository.findByIdAndUserId(1L, 2L)).thenReturn(Optional.of(existing));
        when(noteRepository.save(any(Note.class))).thenAnswer(inv -> inv.getArgument(0));

        NoteResponseDto result = noteService.updateNote(1L, dto("Nowy"), 2L);

        assertEquals("Nowy", result.getTitle());
        assertNotNull(result.getUpdatedAt());
    }
}
