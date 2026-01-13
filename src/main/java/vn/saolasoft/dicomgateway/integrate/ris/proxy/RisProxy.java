package vn.saolasoft.dicomgateway.integrate.ris.proxy;

import feign.Logger;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import vn.saolasoft.dicomgateway.integrate.ris.dto.StoreStudyDTO;

import java.net.URI;

@FeignClient(name = "risProxy", url = "url-placeholder", configuration = RisProxy.ClientConfiguration.class)
public interface RisProxy {

    @PostMapping("/study")
    feign.Response sendStudy(URI uri,
                             @RequestHeader("Authorization") String auth,
                             @RequestBody StoreStudyDTO entity);

    class ClientConfiguration {
        @Bean
        Logger.Level feignLoggerLevel() {
            return Logger.Level.FULL;
        }
    }
}
