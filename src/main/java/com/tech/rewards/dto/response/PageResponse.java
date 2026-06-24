package com.tech.rewards.dto.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic pagination wrapper DTO used to deliver sliced collections of data.
 * Captures core structural metadata required for frontend pagination controls.
 *
 * @param <T> the type of data content held within the paginated list page
 */

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PageResponse<T> {
	 private List<T> content;
	    private int page;
	    private int size;
	    private long totalElements;
	}
