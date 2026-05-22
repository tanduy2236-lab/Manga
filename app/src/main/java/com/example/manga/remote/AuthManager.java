package com.example.manga.remote;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;


public class AuthManager {

    private FirebaseAuth auth;

    public AuthManager(){

        auth = FirebaseAuth.getInstance();

    }
    public String getUid(){

        if(FirebaseAuth.getInstance()
                .getCurrentUser()!=null){

            return FirebaseAuth.getInstance()
                    .getCurrentUser()
                    .getUid();
        }

        return null;
    }
    public FirebaseUser getCurrentUser(){

        return auth.getCurrentUser();

    }

    public void login(String email,
                      String password,
                      AuthCallback callback){

        auth.signInWithEmailAndPassword(email,password)
                .addOnCompleteListener(task -> {

                    if(task.isSuccessful()){

                        callback.onSuccess();

                    }else{

                        String error =
                                task.getException()!=null ?
                                        task.getException().getMessage()
                                        :"Unknown error";

                        Log.e("FIREBASE_LOGIN",error);

                        callback.onError(error);

                    }



                });

    }

    public void register(String email,
                         String password,
                         AuthCallback callback){

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if(task.isSuccessful()){
                        callback.onSuccess();
                    }else{

                        Exception e = task.getException();

                        if(e instanceof FirebaseAuthWeakPasswordException){
                            callback.onError("Password quá yếu (>=6 ký tự)");
                        }
                        else if(e instanceof FirebaseAuthUserCollisionException){
                            callback.onError("Email đã tồn tại");
                        }
                        else if(e instanceof FirebaseAuthInvalidCredentialsException){
                            callback.onError("Email không hợp lệ");
                        }
                        else{
                            callback.onError(
                                    e != null ? e.getMessage() : "Register failed"
                            );
                        }

                    }

                });
    }
    public void logout(){
        FirebaseAuth
                .getInstance()
                .signOut();
    }

}