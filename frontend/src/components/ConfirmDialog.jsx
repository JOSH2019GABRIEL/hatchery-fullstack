import Modal from "./Modal";

export default function ConfirmDialog({ title, message, onConfirm, onCancel }) {
  return (
    <Modal
      title={title}
      onClose={onCancel}
      width="400px"
      footer={
        <>
          <button className="btn btn-secondary" onClick={onCancel}>Cancel</button>
          <button className="btn btn-danger" onClick={onConfirm}>Confirm</button>
        </>
      }
    >
      <p style={{ margin: 0, whiteSpace: "pre-wrap" }}>{message}</p>
    </Modal>
  );
}
