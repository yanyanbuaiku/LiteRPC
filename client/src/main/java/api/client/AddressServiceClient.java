package api.client;


import api.dto.Address;
import literpc.annotation.LiteRpcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@LiteRpcClient(name = "AddressService", url = "http://localhost:8081")
public interface AddressServiceClient {
    @GetMapping("/addresses/{id}")
    Address getAddressById(@PathVariable Long id);
}
