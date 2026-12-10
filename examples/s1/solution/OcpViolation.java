package solution;

/** 새 채널은 클래스를 더해서 붙인다. 이미 돌아가는 클래스는 고치지 않는다 */
public class OcpViolation {

    public enum Channel { SMS, EMAIL, KAKAO }

    public record Member(String name, Channel channel, String phone, String email) {}

    /** 실제로 보내는 곳. 예제에서는 보낸 내용을 모아 둔다 */
    public interface Gateway {
        void push(String address, String text);
    }

    /** 채널마다 지키는 약속 */
    public interface Notifier {
        void send(Member member, String text);
    }

    public static class SmsNotifier implements Notifier {
        private final Gateway gateway;

        public SmsNotifier(Gateway gateway) {
            this.gateway = gateway;
        }

        public void send(Member member, String text) {
            gateway.push("sms:" + member.phone(), text);
        }
    }

    public static class EmailNotifier implements Notifier {
        private final Gateway gateway;

        public EmailNotifier(Gateway gateway) {
            this.gateway = gateway;
        }

        public void send(Member member, String text) {
            gateway.push("mail:" + member.email(), text);
        }
    }

    /** 새 채널. 이 클래스를 더했다 */
    public static class KakaoNotifier implements Notifier {
        private final Gateway gateway;

        public KakaoNotifier(Gateway gateway) {
            this.gateway = gateway;
        }

        public void send(Member member, String text) {
            gateway.push("kakao:" + member.phone(), text);
        }
    }

    /** 채널에 맞는 객체를 만드는 곳. 채널을 가르는 분기는 여기 한 곳에만 있다 */
    public static Notifier notifierFor(Channel channel, Gateway gateway) {
        return switch (channel) {
            case SMS -> new SmsNotifier(gateway);
            case EMAIL -> new EmailNotifier(gateway);
            case KAKAO -> new KakaoNotifier(gateway);
        };
    }

    public static class ReturnNotice {
        private final Gateway gateway;

        public ReturnNotice(Gateway gateway) {
            this.gateway = gateway;
        }

        public void send(Member member, String text) {
            notifierFor(member.channel(), gateway).send(member, text);
        }
    }
}
