package core;

import dto.Board;
import dto.BoardToCreateDTO;
import dto.BoardToUpdateDTO;
import retrofit2.Call;
import retrofit2.http.*;

public interface BoardApi {
    @GET("boards/{id}")
    Call<Board> getBoard(@Path("id") final String id);

    @POST("boards")
    Call<Board> createBoard(@Body final BoardToCreateDTO boardToCreate);

    @PUT("boards/{id}")
    Call<Board> updateBoard(@Path("id") final String id, @Body final BoardToUpdateDTO boardToUpdate);

    @DELETE("boards/{id}")
    Call<Void> deleteBoard(@Path("id") final String id);
}
