package vn.saolasoft.dicomgateway.integrate.storeserver.proxy;

import feign.Logger;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import vn.saolasoft.dicomgateway.integrate.storeserver.dto.StudyDicomTagDto;

import java.net.URI;

@FeignClient(name = "storeProxy", url = "url-placeholder", configuration = StoreProxy.ClientConfiguration.class)
public interface StoreProxy {

    @PostMapping("/location")
    feign.Response storeStudyDicomTag(URI uri,
                                      @RequestHeader("Authorization") String auth,
                                      @RequestBody StudyDicomTagDto entity);

    class ClientConfiguration {
        @Bean
        Logger.Level feignLoggerLevel() {
            return Logger.Level.FULL;
        }
    }
}
