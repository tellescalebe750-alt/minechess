package com.minechess.service;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChessEngineService {

    public record MoveResult(boolean valid, String san, String fen, boolean gameOver,
                             boolean checkmate, boolean stalemate, boolean draw, String winner) {
    }

    public MoveResult validateAndApply(Board board, String from, String to, String promotion) {
        Square fromSquare = Square.fromValue(from.toUpperCase());
        Square toSquare = Square.fromValue(to.toUpperCase());

        Move move;
        if (promotion != null && !promotion.isEmpty()) {
            Piece promoPiece = parsePromotion(promotion, board);
            move = new Move(fromSquare, toSquare, promoPiece);
        } else {
            move = new Move(fromSquare, toSquare);
        }

        List<Move> legalMoves = board.legalMoves();
        Move matchedMove = null;
        for (Move legal : legalMoves) {
            if (legal.getFrom() == move.getFrom() && legal.getTo() == move.getTo()) {
                if (promotion != null && !promotion.isEmpty()) {
                    if (legal.getPromotion() == move.getPromotion()) {
                        matchedMove = legal;
                        break;
                    }
                } else {
                    matchedMove = legal;
                    break;
                }
            }
        }

        if (matchedMove == null) {
            return new MoveResult(false, null, board.getFen(), false, false, false, false, null);
        }

        String san = board.doMove(matchedMove) ? matchedMove.toString() : null;
        if (san == null) {
            return new MoveResult(false, null, board.getFen(), false, false, false, false, null);
        }

        String fen = board.getFen();
        boolean checkmate = board.isMated();
        boolean stalemate = board.isStaleMate();
        boolean draw = board.isDraw();
        boolean gameOver = checkmate || stalemate || draw;

        String winner = null;
        if (checkmate) {
            // The side that just moved won (current side to move is the loser)
            winner = board.getSideToMove() == com.github.bhlangonijr.chesslib.Side.WHITE ? "BLACK" : "WHITE";
        }

        return new MoveResult(true, san, fen, gameOver, checkmate, stalemate, draw, winner);
    }

    private Piece parsePromotion(String promotion, Board board) {
        boolean isWhite = board.getSideToMove() == com.github.bhlangonijr.chesslib.Side.WHITE;
        return switch (promotion.toLowerCase()) {
            case "q" -> isWhite ? Piece.WHITE_QUEEN : Piece.BLACK_QUEEN;
            case "r" -> isWhite ? Piece.WHITE_ROOK : Piece.BLACK_ROOK;
            case "b" -> isWhite ? Piece.WHITE_BISHOP : Piece.BLACK_BISHOP;
            case "n" -> isWhite ? Piece.WHITE_KNIGHT : Piece.BLACK_KNIGHT;
            default -> isWhite ? Piece.WHITE_QUEEN : Piece.BLACK_QUEEN;
        };
    }
}
