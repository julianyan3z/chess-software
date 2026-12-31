package software.ulpgc.chess.architecture.ports.in;

/** Groups the room operations offered to the input adapters. */
public record RoomUseCases(CreateRoomUseCase createRoom, JoinRoomUseCase joinRoom, PlayMoveUseCase playMove,
                           FindRoomByCodeUseCase findRoomByCode, FindMatchByIdUseCase findMatchById,
                           ListRoomsUseCase listRooms,
                           FindPlayerStatisticsUseCase findPlayerStatistics) {
}
