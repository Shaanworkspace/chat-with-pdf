package com.shaanlab.chatpdf.dto;

public record Passage(int rank,
                      int page,
                      int chunkIndex,
					  Double score,
                      String text
                      ) {
}
