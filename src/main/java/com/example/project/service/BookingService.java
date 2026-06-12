package com.example.project.service;

import com.example.project.enums.BookingStatus;
import com.example.project.exception.BookingException;
import com.example.project.exception.NotFoundException;
import com.example.project.model.dto.request.BookingRequest;
import com.example.project.model.dto.request.BookingStatusUpdate;
import com.example.project.model.entity.Booking;
import com.example.project.model.entity.Court;
import com.example.project.repository.BookingRepository;
import com.example.project.security.principal.CustomerUserDetails;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final CourtService courtService;

    @Transactional
    public Booking bookCourt(Long id, BookingRequest request) {
        if (request.getStartTime().isAfter(request.getEndTime())) {
            throw new BookingException("startTime must before endTime");
        }
        // Kiểm tra trong khoảng thời gian này đã có người đặt chưa
        if (bookingRepository.isDuplicateBooking(id, request.getStartTime(), request.getEndTime(), BookingStatus.CANCELLED)) {
            throw new RuntimeException("Khoảng thời gian này đã có người đặt");
        }
        Court court = courtService.findById(id);
        // Lấy người dùng hiện tại
        CustomerUserDetails customerUserDetails = (CustomerUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // Tạo booking
        Booking booking = Booking.builder()
                .court(court)
                .user(customerUserDetails.getUser())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .price(court.getPrice())
                .status(BookingStatus.PENDING)
                .build();
        return bookingRepository.save(booking);
    }

    public Page<Booking> findBookingOfUser(Integer page, Integer size) {
        CustomerUserDetails customerUserDetails = (CustomerUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByUser(customerUserDetails.getUser(), pageable);
    }

    public Booking findById(Long id) {
        return bookingRepository.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy booking có id: " + id));
    }

    public Booking updateStatus(Long id, BookingStatusUpdate bookingStatusUpdate) {
        Booking booking = findById(id);
        booking.setStatus(bookingStatusUpdate.getStatus());
        return bookingRepository.save(booking);
    }
}
