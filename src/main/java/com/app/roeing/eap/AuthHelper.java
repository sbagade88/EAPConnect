package com.app.roeing.eap;
import com.microsoft.aad.msal4j.*;

import java.net.MalformedURLException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class AuthHelper {

    private static final String CLIENT_ID = "c647dc08-3cf1-475f-9c85-204612ce4145";
    private static final String TENANT_ID = "b96b8749-58f6-43e2-9ecd-f174566e0c6f";
    private static final String CLIENT_SECRET = "O158Q~-C6R.VDSMIM~fjLU_NGZX8cboYx7w0bcNS"; // Get from Azure portal
    private static final String AUTHORITY = "https://login.microsoftonline.com/" + TENANT_ID;
    private static final Set<String> SCOPE = Collections.singleton("https://graph.microsoft.com/.default");

    public static String getAccessToken() throws MalformedURLException {
        ConfidentialClientApplication app = ConfidentialClientApplication.builder(
                        CLIENT_ID,
                        ClientCredentialFactory.createFromSecret(CLIENT_SECRET))
                .authority(AUTHORITY)
                .build();

        ClientCredentialParameters parameters =
                ClientCredentialParameters.builder(SCOPE).build();

        CompletableFuture<IAuthenticationResult> future = app.acquireToken(parameters);
        return future.join().accessToken();
    }
}
